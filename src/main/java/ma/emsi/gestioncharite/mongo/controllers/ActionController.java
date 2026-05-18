package ma.emsi.gestioncharite.mongo.controllers;

import lombok.RequiredArgsConstructor;
import ma.emsi.gestioncharite.entities.CharityAction;
import ma.emsi.gestioncharite.entities.CharityAction.StatutAction;
import ma.emsi.gestioncharite.mongo.entities.ActionLog;
import ma.emsi.gestioncharite.mongo.entities.MediaFile;
import ma.emsi.gestioncharite.mongo.services.ActionLogService;
import ma.emsi.gestioncharite.mongo.services.MediaService;
import ma.emsi.gestioncharite.services.interfaces.CharityActionService;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * API REST pour la gestion des actions de charité.
 * Base URL : /api/actions
 *
 * Utilise :
 *  - CharityActionService  → logique métier JPA (existant)
 *  - ActionLogService      → logs MongoDB
 *  - MediaService          → upload/récupération médias GridFS
 */
@RestController
@RequestMapping("/api/actions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ActionController {

    private final CharityActionService charityActionService;
    private final ActionLogService actionLogService;
    private final MediaService mediaService;

    // ─────────────────────────────────────────────
    //  CRUD
    // ─────────────────────────────────────────────

    /** GET /api/actions – liste toutes les actions */
    @GetMapping
    public ResponseEntity<List<CharityAction>> getAll() {
        return ResponseEntity.ok(charityActionService.findAll());
    }

    /** GET /api/actions/{id} – détail d'une action */
    @GetMapping("/{id}")
    public ResponseEntity<CharityAction> getById(@PathVariable Long id) {
        return charityActionService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** GET /api/actions/statut/{statut} – filtrer par statut (ACTIVE, ARCHIVEE, TERMINEE) */
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<CharityAction>> getByStatut(@PathVariable StatutAction statut) {
        return ResponseEntity.ok(charityActionService.findByStatut(statut));
    }

    /** GET /api/actions/categorie/{categoryId} – filtrer par catégorie */
    @GetMapping("/categorie/{categoryId}")
    public ResponseEntity<List<CharityAction>> getByCategorie(@PathVariable Long categoryId) {
        return ResponseEntity.ok(charityActionService.findByCategoryId(categoryId));
    }

    /** GET /api/actions/search?q=education – recherche par mot-clé dans le titre */
    @GetMapping("/search")
    public ResponseEntity<List<CharityAction>> search(@RequestParam String q) {
        return ResponseEntity.ok(charityActionService.search(q));
    }

    /**
     * GET /api/actions/populaires – actions triées par montant collecté décroissant.
     * "Populaires" = celles qui ont le plus collecté par rapport à leur objectif.
     */
    @GetMapping("/populaires")
    public ResponseEntity<List<CharityAction>> getPopulaires() {
        List<CharityAction> all = charityActionService.findByStatut(StatutAction.ACTIVE);
        all.sort((a, b) -> Double.compare(
                b.getMontantActuel() != null ? b.getMontantActuel() : 0,
                a.getMontantActuel() != null ? a.getMontantActuel() : 0
        ));
        return ResponseEntity.ok(all);
    }

    /**
     * GET /api/actions/{id}/progression – retourne le pourcentage de progression
     * vers l'objectif de collecte.
     */
    @GetMapping("/{id}/progression")
    public ResponseEntity<Map<String, Object>> getProgression(@PathVariable Long id) {
        return charityActionService.findById(id).map(action -> {
            double objectif = action.getObjectifCollecte() != null ? action.getObjectifCollecte() : 1;
            double actuel   = action.getMontantActuel()  != null ? action.getMontantActuel()  : 0;
            double pct      = Math.min(100.0, (actuel / objectif) * 100);
            return ResponseEntity.ok(Map.of(
                    "actionId",          id,
                    "titre",             action.getTitre(),
                    "objectif",          objectif,
                    "montantActuel",     actuel,
                    "pourcentage",       Math.round(pct * 10) / 10.0,
                    "resteACollecter",   Math.max(0, objectif - actuel)
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** POST /api/actions – créer une nouvelle action */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN_ORG','SUPER_ADMIN')")
    public ResponseEntity<CharityAction> create(@RequestBody CharityAction action,
                                                 Principal principal) {
        CharityAction saved = charityActionService.save(action);
        actionLogService.log(
                "ACTION_CREATED", null, principal.getName(),
                saved.getId(), saved.getTitre(),
                "Nouvelle action créée : " + saved.getTitre()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** PUT /api/actions/{id} – modifier une action */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN_ORG','SUPER_ADMIN')")
    public ResponseEntity<CharityAction> update(@PathVariable Long id,
                                                 @RequestBody CharityAction action,
                                                 Principal principal) {
        action.setId(id);
        CharityAction updated = charityActionService.update(action);
        actionLogService.log(
                "ACTION_UPDATED", null, principal.getName(),
                id, updated.getTitre(), "Action modifiée"
        );
        return ResponseEntity.ok(updated);
    }

    /** PUT /api/actions/{id}/archiver */
    @PutMapping("/{id}/archiver")
    @PreAuthorize("hasAnyRole('ADMIN_ORG','SUPER_ADMIN')")
    public ResponseEntity<CharityAction> archiver(@PathVariable Long id, Principal principal) {
        CharityAction updated = charityActionService.archiver(id);
        actionLogService.log("ACTION_ARCHIVED", null, principal.getName(),
                id, updated.getTitre(), "Action archivée");
        return ResponseEntity.ok(updated);
    }

    /** PUT /api/actions/{id}/terminer */
    @PutMapping("/{id}/terminer")
    @PreAuthorize("hasAnyRole('ADMIN_ORG','SUPER_ADMIN')")
    public ResponseEntity<CharityAction> terminer(@PathVariable Long id, Principal principal) {
        CharityAction updated = charityActionService.terminer(id);
        actionLogService.log("ACTION_ENDED", null, principal.getName(),
                id, updated.getTitre(), "Action marquée terminée");
        return ResponseEntity.ok(updated);
    }

    /** DELETE /api/actions/{id} */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        charityActionService.findById(id).ifPresent(action -> {
            mediaService.supprimerTousParAction(id);
            charityActionService.delete(id);
            actionLogService.log("ACTION_DELETED", null, principal.getName(),
                    id, action.getTitre(), "Action supprimée");
        });
        return ResponseEntity.noContent().build();
    }

    // ─────────────────────────────────────────────
    //  MÉDIAS (GridFS)
    // ─────────────────────────────────────────────

    /**
     * POST /api/actions/{id}/media
     * Upload une image ou vidéo vers MongoDB GridFS.
     *
     * Paramètre de formulaire :
     *   file      = le fichier
     *   principale = true/false (optionnel, default false)
     */
    @PostMapping("/{id}/media")
    @PreAuthorize("hasAnyRole('ADMIN_ORG','SUPER_ADMIN')")
    public ResponseEntity<MediaFile> uploadMedia(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "principale", defaultValue = "false") boolean principale,
            Principal principal) throws IOException {

        MediaFile saved = mediaService.upload(file, id, null, principale);
        actionLogService.log(
                "MEDIA_UPLOADED", null, principal.getName(), id, null,
                "Média uploadé : " + file.getOriginalFilename(),
                Map.of("fileName", file.getOriginalFilename(),
                       "size", file.getSize(),
                       "contentType", file.getContentType())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** GET /api/actions/{id}/media – liste des métadonnées des médias d'une action */
    @GetMapping("/{id}/media")
    public ResponseEntity<List<MediaFile>> getMedias(@PathVariable Long id) {
        return ResponseEntity.ok(mediaService.getMediasParAction(id));
    }

    /**
     * GET /api/actions/{actionId}/media/{mediaId}/fichier
     * Retourne le fichier binaire depuis GridFS (pour affichage dans le navigateur).
     */
    @GetMapping("/{actionId}/media/{mediaId}/fichier")
    public ResponseEntity<org.springframework.core.io.Resource> getFichier(
            @PathVariable Long actionId,
            @PathVariable String mediaId) throws IOException {

        MediaFile meta = mediaService.findById(mediaId)
                .orElseThrow(() -> new RuntimeException("Média introuvable"));

        GridFsResource resource = mediaService.getResource(meta.getGridFsId());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(meta.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + meta.getNomFichier() + "\"")
                .body(resource);
    }

    /** DELETE /api/actions/{actionId}/media/{mediaId} */
    @DeleteMapping("/{actionId}/media/{mediaId}")
    @PreAuthorize("hasAnyRole('ADMIN_ORG','SUPER_ADMIN')")
    public ResponseEntity<Void> deleteMedia(@PathVariable Long actionId,
                                             @PathVariable String mediaId,
                                             Principal principal) {
        mediaService.supprimer(mediaId);
        actionLogService.log("MEDIA_DELETED", null, principal.getName(),
                actionId, null, "Média supprimé : " + mediaId);
        return ResponseEntity.noContent().build();
    }

    // ─────────────────────────────────────────────
    //  LOGS (lecture)
    // ─────────────────────────────────────────────

    /** GET /api/actions/{id}/logs – logs MongoDB de cette action */
    @GetMapping("/{id}/logs")
    @PreAuthorize("hasAnyRole('ADMIN_ORG','SUPER_ADMIN')")
    public ResponseEntity<List<ActionLog>> getLogs(@PathVariable Long id) {
        return ResponseEntity.ok(actionLogService.getLogsParAction(id));
    }
}
