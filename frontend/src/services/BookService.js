import axios from 'axios'

const apiUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080'
const booksUrl = `${apiUrl}/api/books`

export function getBooks() {
  return axios.get(booksUrl)
}

export function getBook(id) {
  return axios.get(`${booksUrl}/${id}`)
}

export function createBook(book) {
  return axios.post(booksUrl, book)
}

export function updateBook(id, book) {
  return axios.put(`${booksUrl}/${id}`, book)
}

export function deleteBook(id) {
  return axios.delete(`${booksUrl}/${id}`)
}
