import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import Button from 'react-bootstrap/Button'
import Table from 'react-bootstrap/Table'
import { deleteBook, getBooks } from '../services/BookService'

function BookList() {
  const [books, setBooks] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    getBooks()
      .then(({ data }) => setBooks(data))
      .catch(() => setError('No se pudo cargar la lista de libros.'))
  }, [])

  async function removeBook(id) {
    setError('')
    try {
      await deleteBook(id)
      setBooks((current) => current.filter((book) => book.id !== id))
    } catch {
      setError('No se pudo eliminar el libro.')
    }
  }

  return (
    <>
      <div className="d-flex justify-content-between align-items-center mb-3 gap-2">
        <h1 className="h4 mb-0">Lista de libros</h1>
        <Button as={Link} to="/add" variant="success">Agregar libro</Button>
      </div>
      {error && <p className="text-danger" role="alert">{error}</p>}
      {books === null && !error && <p>Cargando libros...</p>}
      {books?.length === 0 && <p>Todavía no hay libros.</p>}
      {books?.length > 0 && (
        <Table striped bordered responsive>
          <thead>
            <tr>
              <th>Título</th>
              <th>Autor</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {books.map((book) => (
              <tr key={book.id}>
                <td>{book.title}</td>
                <td>{book.author}</td>
                <td>
                  <Button as={Link} to={`/edit/${book.id}`} size="sm" className="me-2">
                    Editar
                  </Button>
                  <Button variant="danger" size="sm" onClick={() => removeBook(book.id)}>
                    Eliminar
                  </Button>
                </td>
              </tr>
            ))}
          </tbody>
        </Table>
      )}
    </>
  )
}

export default BookList
