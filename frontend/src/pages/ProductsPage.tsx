import { useCallback, useEffect, useState } from 'react'
import { api } from '../api/endpoints'
import type { Produit } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { Card, EmptyState, ErrorBanner, Field, Modal, Spinner, useToast } from '../components/ui'
import { formatPrice } from '../components/format'

interface ProductForm {
  nom: string
  description: string
  prix: string
  image: File | null
}

const emptyForm: ProductForm = { nom: '', description: '', prix: '', image: null }

export default function ProductsPage() {
  const [produits, setProduits] = useState<Produit[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [imgError, setImgError] = useState<Record<number, boolean>>({})
  const [modalOpen, setModalOpen] = useState(false)
  const [editing, setEditing] = useState<Produit | null>(null)
  const [form, setForm] = useState<ProductForm>(emptyForm)
  const [busy, setBusy] = useState(false)
  const [confirmDelete, setConfirmDelete] = useState<Produit | null>(null)
  const toast = useToast()
  const { isGestionnaire } = useAuth()

  const load = useCallback(async () => {
    setError(null)
    try {
      setProduits(await api.produits.all())
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Erreur de chargement')
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  const openCreate = () => {
    setEditing(null)
    setForm(emptyForm)
    setModalOpen(true)
  }

  const openEdit = (p: Produit) => {
    setEditing(p)
    setForm({ nom: p.nom, description: p.description ?? '', prix: String(p.prix), image: null })
    setModalOpen(true)
  }

  const onSubmit = async () => {
    const prix = Number(form.prix)
    if (!form.nom.trim() || Number.isNaN(prix) || prix < 0) {
      toast('Nom obligatoire et prix valide (≥ 0).', 'error')
      return
    }
    setBusy(true)
    try {
      const payload = { nom: form.nom.trim(), description: form.description.trim(), prix }
      if (editing) {
        await api.produits.update(editing.id, payload, form.image)
        toast('Produit modifié ✏️', 'success')
      } else {
        await api.produits.create(payload, form.image)
        toast('Produit créé 🍎', 'success')
      }
      setModalOpen(false)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  const onDelete = async () => {
    if (!confirmDelete) return
    setBusy(true)
    try {
      await api.produits.remove(confirmDelete.id)
      toast('Produit supprimé.', 'success')
      setConfirmDelete(null)
      await load()
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Erreur', 'error')
    } finally {
      setBusy(false)
    }
  }

  return (
    <div>
      <h2 className="page-title">🏷️ Catalogue des produits</h2>
      <p className="page-sub">les douceurs et objets proposés lors des événements</p>

      {isGestionnaire && (
        <div className="toolbar">
          <button className="btn btn-primary" onClick={openCreate}>➕ Nouveau produit</button>
        </div>
      )}

      {error && <ErrorBanner message={error} />}
      {!produits && !error && <Spinner />}

      {produits && produits.length === 0 && <EmptyState>Aucun produit pour le moment.</EmptyState>}

      <div className="grid">
        {produits?.map((p) => (
          <Card
            key={p.id}
            title={p.nom}
            emoji="🍰"
            actions={
              isGestionnaire ? (
                <>
                  <button className="btn btn-yellow btn-sm" onClick={() => openEdit(p)}>✏️</button>
                  <button className="btn btn-danger btn-sm" onClick={() => setConfirmDelete(p)}>🗑️</button>
                </>
              ) : undefined
            }
          >
            {!imgError[p.id] && (
              <img
                className="product-img"
                src={api.produits.imageUrl(p.id)}
                alt={p.nom}
                onError={() => setImgError((m) => ({ ...m, [p.id]: true }))}
              />
            )}
            <p className="small">{p.description || 'Pas de description.'}</p>
            <p className="product-price">{formatPrice(p.prix)}</p>
          </Card>
        ))}
      </div>

      <Modal
        open={modalOpen}
        title={editing ? `✏️ Modifier « ${editing.nom} »` : '➕ Nouveau produit'}
        onClose={() => setModalOpen(false)}
      >
        <div className="form-grid">
          <Field label="Nom (30 caractères max)">
            <input type="text" maxLength={30} value={form.nom} onChange={(e) => setForm({ ...form, nom: e.target.value })} required />
          </Field>
          <Field label="Prix (€)">
            <input type="number" min={0} step="0.01" value={form.prix} onChange={(e) => setForm({ ...form, prix: e.target.value })} required />
          </Field>
        </div>
        <Field label="Description (255 caractères max)">
          <textarea maxLength={255} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
        </Field>
        <Field label="🖼️ Image (optionnel)" hint="Seules les images sont acceptées par l'API.">
          <input type="file" accept="image/*" onChange={(e) => setForm({ ...form, image: e.target.files?.[0] ?? null })} />
        </Field>
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setModalOpen(false)}>Annuler</button>
          <button className="btn btn-primary" disabled={busy} onClick={onSubmit}>{editing ? '💾 Enregistrer' : '✨ Créer'}</button>
        </div>
      </Modal>

      <Modal open={!!confirmDelete} title="🗑️ Supprimer le produit ?" onClose={() => setConfirmDelete(null)}>
        <p>Supprimer <strong>{confirmDelete?.nom}</strong> ?</p>
        <div className="form-actions">
          <button className="btn btn-ghost" onClick={() => setConfirmDelete(null)}>Annuler</button>
          <button className="btn btn-danger" disabled={busy} onClick={onDelete}>Oui, supprimer</button>
        </div>
      </Modal>
    </div>
  )
}
