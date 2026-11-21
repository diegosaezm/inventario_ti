import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import Button from 'react-bootstrap/Button'
import Form from 'react-bootstrap/Form'
import { createBook, getBook, updateBook } from '../services/BookService'

function BookForm() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [title, setTitle] = useState('')
  const [author, setAuthor] = useState('')
  const [loading, setLoading] = useState(Boolean(id))
  const [saving, setSaving] = useState(false)
  const [loadError, setLoadError] = useState('')
  const [saveError, setSaveError] = useState('')

  useEffect(() => {
    if (!id) return

    getBook(id)
      .then(({ data }) => {
        setTitle(data.title)
        setAuthor(data.author)
      })
      .catch(() => setLoadError('No se pudo cargar el libro.'))
      .finally(() => setLoading(false))
  }, [id])

  async function saveBook(event) {
    event.preventDefault()
    const book = { title: title.trim(), author: author.trim() }

    if (!book.title || !book.author) {
      setSaveError('Ingresa el título y el autor.')
      return
    }

    setSaveError('')
    setSaving(true)
    try {
      if (id) {
        await updateBook(id, book)
      } else {
        await createBook(book)
      }
      navigate('/')
    } catch {
      setSaveError('No se pudo guardar el libro.')
      setSaving(false)
    }
  }

  return (
    <>
      <h1 className="h4 mb-3">{id ? 'Editar libro' : 'Agregar libro'}</h1>
      {loading && <p>Cargando libro...</p>}
      {(loadError || saveError) && (
        <p className="text-danger" role="alert">{loadError || saveError}</p>
      )}
      <Form onSubmit={saveBook}>
        <fieldset disabled={loading || saving || Boolean(loadError)}>
          <Form.Group className="mb-3" controlId="title">
            <Form.Label>Título</Form.Label>
            <Form.Control value={title} onChange={(event) => setTitle(event.target.value)} required />
          </Form.Group>
          <Form.Group className="mb-3" controlId="author">
            <Form.Label>Autor</Form.Label>
            <Form.Control value={author} onChange={(event) => setAuthor(event.target.value)} required />
          </Form.Group>
          <Button type="submit" className="me-2">{id ? 'Actualizar' : 'Guardar'}</Button>
        </fieldset>
        <Button as={Link} to="/" variant="outline-secondary" className="mt-2">Cancelar</Button>
      </Form>
    </>
  )
}

export default BookForm
