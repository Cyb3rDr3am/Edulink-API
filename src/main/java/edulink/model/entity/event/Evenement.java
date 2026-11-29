package edulink.model.entity.event;


import edulink.model.entity.sell.Produit;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import edulink.model.entity.school.SchoolClass;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public @Data class Evenement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(nullable = false)
    private String nom;
    private String description;
    @Column(nullable = false)
    private LocalDateTime beginDate;
    @Column(nullable = false)
    private LocalDateTime endDate;
    @OneToOne(mappedBy = "evenement", cascade = CascadeType.ALL, orphanRemoval = true)
    private Vente vente;
    @OneToMany(mappedBy = "evenement", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CreneauReservation> creneaux = new ArrayList<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinTable(
        name = "evenement_class",
        joinColumns = @JoinColumn(name = "evenement_id"),
        inverseJoinColumns = @JoinColumn(name = "class_id")
    )
    //@JsonIgnore
    private Set<SchoolClass> classesConcerned;

    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;


    /*** Variables liées au lien preset */
    private Boolean isPreset = false;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evenement_id")
    @JsonIgnore
    private Evenement presetEventLinked; // isPreset == true => référence vers un événement |||| isPreset == false => référence vers un preset
    private String namePreset; // isPreset == true => nom du preset |||| isPreset == false => rien

    public void addVente(Vente vente) {
        this.vente = vente;
        vente.setEvenement(this);
    }
    public void removeVente(Vente vente) {
        this.vente = null;
        vente.setEvenement(null);
    }
    public void addCreneauReservation(CreneauReservation creneau) {
        creneaux.add(creneau);
        creneau.setEvenement(this);
    }
    public void removeCreneauReservation(CreneauReservation creneau) {
        creneaux.remove(creneau);
        creneau.setEvenement(null);
    }
    public void addProduit(Produit produit) {
        vente.addProduit(produit);
    }

    public String toString() {
        return "Evenement{" +
            "id=" + id +
            ", nom='" + nom + '\'' +
            ", description='" + description + '\'' +
            ", beginDate=" + beginDate +
            ", endDate=" + endDate +
            ", vente=" + vente +
            ", creneaux=" + creneaux +
            ", isPreset=" + isPreset +
            ", namePreset=" + namePreset +
        '}';
    }

    public Evenement(String nom, String description, LocalDateTime beginDate, LocalDateTime endDate, Vente vente, List<CreneauReservation> creneaux) {
        this.nom = nom;
        this.description = description;
        this.beginDate = beginDate;
        this.endDate = endDate;
        this.vente = vente;
        this.creneaux = creneaux;
    }

    
    @PrePersist
    protected void onCreate() {
      createdDate = LocalDateTime.now();
    }
  
    @PreUpdate
    protected void onUpdate() {
      updatedDate = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Evenement evenement = (Evenement) o;
        return id == evenement.id &&
                Objects.equals(nom, evenement.nom) &&
                Objects.equals(description, evenement.description) &&
                Objects.equals(beginDate, evenement.beginDate) &&
                Objects.equals(endDate, evenement.endDate) &&
                Objects.equals(vente, evenement.vente) &&
                Objects.equals(creneaux, evenement.creneaux) &&
                isPreset == evenement.isPreset &&
                Objects.equals(namePreset, evenement.namePreset);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nom, description, beginDate, endDate, vente, creneaux, isPreset, namePreset);
    }
}
