package edulink.controller;


import edulink.model.entity.sell.Produit;
import edulink.service.ProduitService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;


@Path("/api/produit")
@Authenticated
public class ProduitController {

    ProduitService produitService;
    @Inject
    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }
    @ConfigProperty(name = "upload.directory")
    String uploadDirectory;


    @Schema(type = SchemaType.STRING, format = "binary")
    public static class UploadItemSchema {
    }
    @POST
    @Operation(summary = "Créer un produit")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    public Response createProduit(@RestForm @PartType(MediaType.APPLICATION_JSON) Produit produit, @RestForm("image")  @Schema(implementation = UploadItemSchema.class) FileUpload file) {
        if (file != null && file.contentType() != null) {
            if (!file.contentType().startsWith("image/")) {
                return Response.status(Response.Status.BAD_REQUEST).entity("Only images are allowed").build();
            }
            produit.setImage(uploadImage(file));
        }
        produitService.createProduit(produit);
        return Response.status(Response.Status.CREATED).entity(produit).build();
    }
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(summary = "Mettre à jour un produit")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    public Response updateProduit(@PathParam("id") long id, @RestForm @PartType(MediaType.APPLICATION_JSON) Produit produit, @RestForm("image")  @Schema(implementation = UploadItemSchema.class) FileUpload file) {
        Produit produitToUpdate = produitService.getProduit(id);
        deleteImage(produitToUpdate.getImage());
        if (file != null && file.contentType() != null) {
            if (!file.contentType().startsWith("image/")) {
                return Response.status(Response.Status.BAD_REQUEST).entity("Only images are allowed").build();
            }
            produit.setImage(uploadImage(file));
        }
        return Response.ok(produitService.updateProduit(id, produit)).build();
    }
    @GET
    @Operation(summary = "Obtenir tous les produits")
    public Response getAllProduits() {
        return Response.ok(produitService.getAllProduits()).build();
    }
    @GET
    @Path("/{id}/details")
    @Operation(summary = "Obtenir un produit par son id")
    public Response getProduit(long id) {
        return Response.ok(produitService.getProduit(id)).build();
    }
    @GET
    @Path("/{id}/image")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    @Operation(summary = "Obtenir l'image d'un produit par son id")
    public Response getImage(long id) {
        Produit produit = produitService.getProduit(id);
        if (produit.getImage() == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return downloadImage(produit.getImage());
    }
    @DELETE
    @Path("/{id}")
    @RolesAllowed({"${roles.admin}", "${roles.organisateur}", "${roles.president}"})
    public Response deleteProduit(long id) {
        produitService.deleteProduit(id);
        return Response.status(Response.Status.NO_CONTENT).build();
    }



    private String uploadImage(FileUpload file) {
        java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDirectory);
        System.out.println(uploadPath.toAbsolutePath());
        try {
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            File file1 = new File(uploadPath.toString(), file.fileName());
            int num = 0;
            while (file1.exists()) {
                num++;
                file1 = new File(uploadPath.toString(), num + "_" + file.fileName());
            }
            Files.copy(file.uploadedFile().toAbsolutePath(), file1.toPath());
            return file1.getName();

        } catch (IOException e) {
            throw new RuntimeException("Failed to save file", e);
        }
    }
    private Response downloadImage(String imageName) {
        java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDirectory);
        java.nio.file.Path filePath = uploadPath.resolve(imageName);
        if (!Files.exists(filePath)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        String contentDisposition = "attachment; filename=\"" + imageName + "\"";

        return Response.ok(filePath.toFile())
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .build();
    }
    private void deleteImage(String imageName) {
        if (imageName == null) {
            return;
        }
        java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDirectory);
        java.nio.file.Path filePath = uploadPath.resolve(imageName);
        if (Files.exists(filePath)) {
            try {
                Files.delete(filePath);
            } catch (IOException e) {
                throw new RuntimeException("Failed to delete file", e);
            }
        }
    }
}
