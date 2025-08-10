package com.snim.economat.web.rest;

import com.snim.economat.service.CommandeService;
import com.snim.economat.service.dto.CommandeDTO;
import com.snim.economat.service.pdf.PdfGenerationService;
import java.io.IOException;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class CommandePdfResource {

    private final Logger log = LoggerFactory.getLogger(CommandePdfResource.class);
    private final CommandeService commandeService;
    private final PdfGenerationService pdfGenerationService;

    public CommandePdfResource(CommandeService commandeService, PdfGenerationService pdfGenerationService) {
        this.commandeService = commandeService;
        this.pdfGenerationService = pdfGenerationService;
    }

    @GetMapping("/commandes/{id}/pdf")
    public ResponseEntity<byte[]> generatePdf(@PathVariable Long id) {
        log.debug("REST request to generate PDF for Commande : {}", id);
        
        try {
            log.debug("Recherche de la commande avec l'ID : {}", id);
            Optional<CommandeDTO> commandeOpt = commandeService.findOne(id);
            
            if (commandeOpt.isEmpty()) {
                log.warn("Commande non trouvée avec l'ID : {}", id);
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande non trouvée avec l'id : " + id);
            }
            
            CommandeDTO commandeDTO = commandeOpt.get();
            log.debug("Commande trouvée : {}", commandeDTO.getNumeroCommande());
            
            log.debug("Génération du PDF pour la commande : {}", commandeDTO.getNumeroCommande());
            byte[] pdfBytes = pdfGenerationService.generateCommandePdf(commandeDTO);
            
            String filename = "commande_" + commandeDTO.getNumeroCommande() + ".pdf";
            log.debug("PDF généré avec succès. Taille : {} octets. Nom du fichier : {}", pdfBytes.length, filename);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
            
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            log.error("Erreur lors de la génération du PDF pour la commande {}", id, e);
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR, 
                "Erreur lors de la génération du PDF : " + e.getMessage()
            );
        } catch (Exception e) {
            log.error("Erreur inattendue lors de la génération du PDF pour la commande {}", id, e);
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR, 
                "Erreur inattendue : " + e.getMessage()
            );
        }
    }
}
