import { BrowserRouter, Link, Route, Routes } from 'react-router-dom'
import Container from 'react-bootstrap/Container'
import Navbar from 'react-bootstrap/Navbar'
import BookList from './components/BookList'
import BookForm from './components/BookForm'

function App() {
  return (
    <BrowserRouter>
      <Navbar bg="dark" variant="dark" className="mb-4">
        <Container>
          <Navbar.Brand as={Link} to="/">Gestión de libros</Navbar.Brand>
        </Container>
      </Navbar>
      <Container as="main">
        <Routes>
          <Route path="/" element={<BookList />} />
          <Route path="/add" element={<BookForm key="add" />} />
          <Route path="/edit/:id" element={<BookForm key="edit" />} />
        </Routes>
      </Container>
    </BrowserRouter>
  )
}

export default App
