// Types miroir des entités/DTO de l'API Quarkus Edulink (edulink.model.*)

export type UserRole = 'ADMIN' | 'PRESIDENT' | 'ORGANISATEUR' | 'PARENT' | 'ENSEIGNANT' | 'VISITEUR'
export type UserSex = 'HOMME' | 'FEMME'

export interface UserEdulink {
  id: number
  username: string
  firstName: string
  lastName: string
  roles: UserRole[]
  phoneNumber: string
  mail: string
  address: string
  city: string
  postcode: number
  sex: UserSex
  panier?: PanierItem[]
  hasReductionOnNextCommand?: boolean
  lastTimeSpinReduction?: string | null
}

export interface AuthenticateResponse {
  token: string
  id: number
  username: string
  roles: UserRole[]
}

export interface Child {
  id: number
  firstName: string
  lastName: string
  age: number
  sex: UserSex
}

export interface ChildRequest {
  firstName: string
  lastName: string
  age: number
  sex: UserSex
  idsResponsibles?: number[]
}

export interface ExistantChildRequest {
  userId: number
  childrenIds: number[]
}

export interface ClassLevel {
  id: number
  levelName: string
}

export interface SchoolClass {
  id: number
  className: string
  teacher?: UserEdulink | null
}

export interface SchoolClassRequest {
  schoolClassName: string
  classLevelName: string
  listExistantStudents?: number[]
  listNewStudents?: ChildRequest[]
  idTeacher?: number | null
}

export interface ChildSchoolClassResponse {
  idChild: number
  schoolClass: SchoolClass | null
}

export interface CreneauReservation {
  id?: number
  beginDate: string
  endDate: string
  lieu: string
}

export interface Produit {
  id: number
  nom: string
  description: string
  prix: number
}

export interface Vente {
  id: number
  venteSeule: boolean
  produits: Produit[]
  debutVente: string
  finVente: string
  finPaiement: string
}

export interface VenteRequest {
  produitsId: number[]
  estVenteSeule: boolean
  debutVente: string
  finVente: string
  finPaiement: string
}

export interface Evenement {
  id: number
  nom: string
  description: string
  beginDate: string
  endDate: string
  vente: Vente | null
  creneaux: CreneauReservation[]
  classesConcerned: SchoolClass[]
  createdDate?: string
  updatedDate?: string
  isPreset: boolean
  namePreset?: string | null
}

export interface EvenementRequest {
  nom: string
  beginDate: string
  endDate: string
  description: string
  vente: VenteRequest
  creneaux: CreneauReservation[]
}

export interface CreateEvenementFromPresetFieldsRequest {
  nom?: string
  description?: string
  beginDate?: string
  endDate?: string
  debutVente?: string
  finVente?: string
  finPaiement?: string
  creneaux?: CreneauReservation[]
  schoolClassesIds?: number[]
}

export interface PanierItem {
  id: number
  evenement: Evenement
  produit: Produit
  quantite: number
}

export interface PanierRequest {
  idProduit: number
  idEvenement: number
  quantite: number
}

export interface PanierPriceResponse {
  priceWithoutReduction: number
  valueReduction: number
  priceWithReduction: number
}

export interface CommandeItem {
  id: number
  produit: Produit
  quantite: number
  priceAtPurchase: number
}

export interface Commande {
  id: number
  evenement: Evenement
  commandeItems: CommandeItem[]
  paid: boolean
  delivered: boolean
  user: UserEdulink
  reductionValue: number
  commandPrice: number
  createdDate: string
  updatedDate?: string
}

export interface UserRequest {
  username: string
  firstName: string
  lastName: string
  roles: UserRole[]
  phoneNumber: string
  mail: string
  address: string
  city: string
  postcode: number
  sex: UserSex
}

export interface LoginRequest {
  username: string
  password: string
}

export interface CommandeCreneauResponse {
  idCommande: number
  creneauAssociated: CreneauReservation[]
  idEvenement: number
  nomEvenement: string
}

export interface ReminderInfoUserEvenementResponse {
  newEvents: Record<number, string>
  eventsSellsAlmostFinished: Record<number, string>
  commandsEventsToPay: Record<number, string>
  commandsCreneaux: Record<number, CommandeCreneauResponse>
}
