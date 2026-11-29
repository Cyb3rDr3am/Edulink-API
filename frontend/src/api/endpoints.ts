import { apiFetch, qs, API_BASE } from './client'
import type {
  AuthenticateResponse,
  Child,
  ChildRequest,
  ChildSchoolClassResponse,
  ClassLevel,
  Commande,
  CreateEvenementFromPresetFieldsRequest,
  Evenement,
  EvenementRequest,
  ExistantChildRequest,
  PanierItem,
  PanierPriceResponse,
  Produit,
  ReminderInfoUserEvenementResponse,
  SchoolClass,
  SchoolClassRequest,
  UserEdulink,
  UserRequest,
  UserRole,
} from './types'

const json = (body: unknown) => JSON.stringify(body)

/** Construit le FormData attendu par POST/PUT /api/produit (multipart : part "produit" en JSON + part "image"). */
function produitFormData(produit: { nom: string; description?: string; prix: number }, image?: File | null): FormData {
  const fd = new FormData()
  fd.append('produit', new Blob([JSON.stringify(produit)], { type: 'application/json' }))
  if (image) fd.append('image', image)
  return fd
}

export const api = {
  auth: {
    login: (username: string, password: string) =>
      apiFetch<AuthenticateResponse>('/connection/authenticate', { method: 'POST', body: json({ username, password }) }),
    logout: () => apiFetch<void>('/connection/logout', { method: 'POST' }),
    refresh: () => apiFetch<string>('/connection/refresh', { method: 'POST' }),
  },

  mail: {
    requestPasswordReset: (mail: string) =>
      apiFetch<void>(`/mail/request-password-reset${qs({ mail })}`),
    confirmPasswordReset: (mail: string, token: string) =>
      apiFetch<void>(`/mail/confirm-password-reset${qs({ mail, token })}`),
  },

  users: {
    me: () => apiFetch<UserEdulink>('/users/me'),
    all: () => apiFetch<UserEdulink[]>('/users'),
    byId: (id: number) => apiFetch<UserEdulink>(`/users/${id}`),
    byUsername: (username: string) => apiFetch<UserEdulink>(`/users/by-username/${encodeURIComponent(username)}`),
    search: (search: string) => apiFetch<UserEdulink[]>(`/users/search${qs({ search })}`),
    teachers: () => apiFetch<UserEdulink[]>('/users/teachers'),
    bySchoolClasses: (ids: number[]) => apiFetch<UserEdulink[]>(`/users/users-by-school-classes${qs({ id_class: ids })}`),
    create: (u: UserRequest) => apiFetch<UserEdulink>('/users', { method: 'POST', body: json(u) }),
    update: (id: number, u: UserRequest) => apiFetch<UserEdulink>(`/users/update-infos/${id}`, { method: 'PUT', body: json(u) }),
    addRoles: (id: number, roles: UserRole[]) => apiFetch<UserEdulink>(`/users/add-roles/${id}`, { method: 'PUT', body: json({ roles }) }),
    setRoles: (id: number, roles: UserRole[]) => apiFetch<UserEdulink>(`/users/set-roles/${id}`, { method: 'PUT', body: json({ roles }) }),
    removeRoles: (id: number, roles: UserRole[]) => apiFetch<UserEdulink>(`/users/remove-roles/${id}`, { method: 'PUT', body: json({ roles }) }),
    resetRoles: (id: number) => apiFetch<UserEdulink>(`/users/reset-roles/${id}`, { method: 'DELETE' }),
    remove: (id: number) => apiFetch<UserEdulink>(`/users/${id}`, { method: 'DELETE' }),
  },

  children: {
    all: () => apiFetch<Child[]>('/children'),
    byId: (id: number) => apiFetch<Child>(`/children/${id}`),
    search: (search: string) => apiFetch<Child[]>(`/children/search${qs({ search })}`),
    byResponsible: (id: number) => apiFetch<Child[]>(`/children/under-responsability-of/${id}`),
    responsiblesOf: (id: number) => apiFetch<UserEdulink[]>(`/children/responsibles/${id}`),
    byClassName: (name: string) => apiFetch<Child[]>(`/children/class${qs({ name })}`),
    create: (c: ChildRequest) => apiFetch<Child>('/children', { method: 'POST', body: json(c) }),
    update: (id: number, c: ChildRequest) => apiFetch<Child>(`/children/update-infos/${id}`, { method: 'PUT', body: json(c) }),
    remove: (id: number) => apiFetch<Child>(`/children/${id}`, { method: 'DELETE' }),
    addExistantToResponsible: (req: ExistantChildRequest) =>
      apiFetch<unknown>('/children/add-existant-to-responsible', { method: 'PUT', body: json(req) }),
    removeExistantFromResponsible: (req: ExistantChildRequest) =>
      apiFetch<unknown>('/children/remove-existant-from-responsible', { method: 'PUT', body: json(req) }),
  },

  school: {
    classes: () => apiFetch<SchoolClass[]>('/school/classes'),
    classById: (id: number) => apiFetch<SchoolClass>(`/school/classes/${id}`),
    classesByLevelName: (level: string) => apiFetch<SchoolClass[]>(`/school/classes/level-name${qs({ level })}`),
    classesByChildren: (childrenIds: number[]) => apiFetch<ChildSchoolClassResponse[]>(`/school/classes/by-children${qs({ id_child: childrenIds })}`),
    createClass: (req: SchoolClassRequest) => apiFetch<SchoolClass>('/school/classes', { method: 'POST', body: json(req) }),
    updateClass: (id: number, req: SchoolClassRequest) => apiFetch<SchoolClass>(`/school/classes/${id}`, { method: 'PUT', body: json(req) }),
    removeClass: (id: number) => apiFetch<SchoolClass>(`/school/classes/${id}`, { method: 'DELETE' }),
    levels: () => apiFetch<ClassLevel[]>('/school/levels'),
    levelById: (id: number) => apiFetch<ClassLevel>(`/school/levels/${id}`),
    createLevel: (name: string) => apiFetch<ClassLevel>(`/school/levels${qs({ name })}`, { method: 'POST' }),
    updateLevel: (id: number, name: string) => apiFetch<ClassLevel>(`/school/levels/${id}${qs({ name })}`, { method: 'PUT' }),
    removeLevel: (id: number) => apiFetch<ClassLevel>(`/school/levels/${id}`, { method: 'DELETE' }),
  },

  events: {
    all: () => apiFetch<Evenement[]>('/evenements'),
    byId: (id: number) => apiFetch<Evenement>(`/evenements/${id}`),
    search: (search: string) => apiFetch<Evenement[]>(`/evenements/search${qs({ search })}`),
    byDate: (beginDate: string, endDate: string) => apiFetch<Evenement[]>(`/evenements/date${qs({ beginDate, endDate })}`),
    create: (req: EvenementRequest, schoolClassesIds: number[]) =>
      apiFetch<Evenement>(`/evenements${qs({ schoolClassesIds })}`, { method: 'POST', body: json(req) }),
    update: (id: number, req: EvenementRequest) => apiFetch<Evenement>(`/evenements/${id}`, { method: 'PUT', body: json(req) }),
    remove: (id: number) => apiFetch<void>(`/evenements/${id}`, { method: 'DELETE' }),
    fromPreset: (idPreset: number) => apiFetch<Evenement>(`/evenements/from-preset${qs({ id_preset: idPreset })}`, { method: 'POST' }),
    fromPresetWithFields: (idPreset: number, fields: CreateEvenementFromPresetFieldsRequest) =>
      apiFetch<Evenement>(`/evenements/from-preset-with-fields${qs({ id_preset: idPreset })}`, { method: 'POST', body: json(fields) }),
  },

  presets: {
    all: () => apiFetch<Evenement[]>('/presets'),
    byId: (id: number) => apiFetch<Evenement>(`/presets/${id}`),
    byEvent: (id: number) => apiFetch<Evenement>(`/presets/by-event/${id}`),
    createFromEvent: (idEvent: number) => apiFetch<Evenement>(`/presets${qs({ id_event: idEvent })}`, { method: 'POST' }),
    createFromEventWithName: (idEvent: number, name: string) =>
      apiFetch<Evenement>(`/presets/with-name${qs({ id_event: idEvent, name_preset: name })}`, { method: 'POST' }),
    rename: (idEvent: number, newName: string) => apiFetch<Evenement>(`/presets${qs({ id_event: idEvent, new_name: newName })}`, { method: 'PUT' }),
    remove: (id: number) => apiFetch<void>(`/presets/${id}`, { method: 'DELETE' }),
  },

  produits: {
    all: () => apiFetch<Produit[]>('/produit'),
    details: (id: number) => apiFetch<Produit>(`/produit/${id}/details`),
    imageUrl: (id: number) => `${API_BASE}/produit/${id}/image`,
    create: (p: { nom: string; description?: string; prix: number }, image?: File | null) =>
      apiFetch<Produit>('/produit', { method: 'POST', body: produitFormData(p, image) }),
    update: (id: number, p: { nom: string; description?: string; prix: number }, image?: File | null) =>
      apiFetch<Produit>(`/produit/${id}`, { method: 'PUT', body: produitFormData(p, image) }),
    remove: (id: number) => apiFetch<void>(`/produit/${id}`, { method: 'DELETE' }),
  },

  panier: {
    get: () => apiFetch<PanierItem[]>('/panier'),
    byEvent: (idEvenement: number) => apiFetch<PanierItem[]>(`/panier/evenement/${idEvenement}`),
    add: (idProduit: number, idEvenement: number, quantite: number) =>
      apiFetch<void>('/panier/add/', { method: 'POST', body: json({ idProduit, idEvenement, quantite }) }),
    update: (idProduit: number, idEvenement: number, quantite: number) =>
      apiFetch<void>('/panier/update/', { method: 'PUT', body: json({ idProduit, idEvenement, quantite }) }),
    remove: (idProduit: number, idEvenement: number) =>
      apiFetch<void>(`/panier/delete/${qs({ idProduit, idEvenement })}`, { method: 'DELETE' }),
    validate: () => apiFetch<void>('/panier/validate'),
    validateEvent: (idEvenement: number) => apiFetch<void>(`/panier/validate/evenement/${idEvenement}`),
    price: () => apiFetch<PanierPriceResponse>('/panier/price'),
    priceEvent: (idEvenement: number) => apiFetch<PanierPriceResponse>(`/panier/price/evenement/${idEvenement}`),
  },

  commandes: {
    mine: () => apiFetch<Commande[]>('/commande'),
    all: () => apiFetch<Commande[]>('/commande/all'),
    byUser: (idUser: number) => apiFetch<Commande[]>(`/commande/byUser/${idUser}`),
    byEvent: (idEvenement: number) => apiFetch<Commande[]>(`/commande/byEvenement/${idEvenement}`),
    byId: (idCommande: number) => apiFetch<Commande>(`/commande/${idCommande}`),
    // le backend attend un body texte "true"/"false" (Content-Type: text/plain)
    payer: (idCommande: number, paid: boolean) =>
      apiFetch<void>(`/commande/payer/${idCommande}`, { method: 'PUT', body: String(paid), headers: { 'Content-Type': 'text/plain' } }),
    livrer: (idCommande: number, delivered: boolean) =>
      apiFetch<void>(`/commande/livrer/${idCommande}`, { method: 'PUT', body: String(delivered), headers: { 'Content-Type': 'text/plain' } }),
    annuler: (idCommande: number) => apiFetch<void>(`/commande/annuler/${idCommande}`, { method: 'DELETE' }),
  },

  reduction: {
    spin: (idUser: number) => apiFetch<boolean>(`/reduction/${idUser}`, { method: 'POST' }),
    hasReduction: (idUser: number) => apiFetch<boolean>(`/reduction/${idUser}`),
  },

  reminders: (idUser: number) => apiFetch<ReminderInfoUserEvenementResponse>(`/remind-info/${idUser}`),
}
