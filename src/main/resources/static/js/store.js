// ALL data access lives in this file (Sections 6 and 7 of the assignment).
// Delivery 2: every function calls the Spring Boot REST API with fetch, using relative URLs.
// The exported functions, their arguments and the JSON shapes are the same as in Delivery 1,
// so no other file had to change. Application data is no longer kept in localStorage.
//
// Errors use the API's error body:
//   { status: 400, message: 'Validation failed', errors: [{ field, message }] }
//   { status: 404 | 409, message: '...', errors: [] }

import { t } from './strings.js';

const API = '/api';

export class ApiError extends Error {
  constructor(status, message, errors = []) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.errors = errors;
  }
}

/* ------------------------------------------------------------------ low level */

/** One place for every HTTP call: sends JSON, returns parsed JSON (or null for 204), throws ApiError. */
async function request(method, path, body) {
  const options = { method, headers: { Accept: 'application/json' } };
  if (body !== undefined) {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(body);
  }

  let response;
  try {
    response = await fetch(`${API}${path}`, options);
  } catch {
    throw new ApiError(0, t('err.unexpected'));
  }

  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new ApiError(
      data?.status ?? response.status,
      data?.message ?? (response.status === 400 ? t('err.validationFailed') : t('err.unexpected')),
      Array.isArray(data?.errors) ? data.errors : [],
    );
  }
  return data;
}

const get = (path) => request('GET', path);
const post = (path, body) => request('POST', path, body);
const put = (path, body) => request('PUT', path, body);
const del = (path) => request('DELETE', path);

/** Fields the API accepts for each record (the shapes of seed.json). */
const authorBody = (a) => ({
  name: a.name ?? '',
  countryId: a.countryId ?? null,
  birthDate: a.birthDate || null,
  deathDate: a.deathDate || null,
});

const bookBody = (b) => ({
  title: b.title ?? '',
  authorIds: [...(b.authorIds ?? [])],
  publicationYear: b.publicationYear ?? null,
  form: b.form || null,
  mode: b.mode || null,
  content: b.content || null,
  themeIds: [...(b.themeIds ?? [])],
});

const readingBody = (r) => ({
  bookId: r.bookId ?? null,
  status: r.status ?? '',
  yearRead: r.yearRead ?? null,
  monthRead: r.monthRead || null, // optional extension used by the monthly chart
  grade: r.grade ?? null,
  recommendedBy: r.recommendedBy?.trim() || null,
  priority: r.priority || null,
  notes: r.notes?.trim() || null,
});

/* ------------------------------------------------------------------ countries & themes */

export async function getCountries() {
  return get('/countries');
}

export async function getThemes() {
  return get('/themes');
}

export async function saveTheme(theme) {
  const body = { name: String(theme.name ?? '').trim() };
  return theme.id ? put(`/themes/${theme.id}`, body) : post('/themes', body);
}

/* ------------------------------------------------------------------ authors */

export async function getAuthors() {
  return get('/authors');
}

export async function saveAuthor(author) {
  const body = authorBody(author);
  return author.id ? put(`/authors/${author.id}`, body) : post('/authors', body);
}

/** The API answers 409 when the author is linked to books, listing their titles. */
export async function deleteAuthor(id) {
  await del(`/authors/${id}`);
}

/* ------------------------------------------------------------------ books */

export async function getBooks() {
  return get('/books');
}

export async function saveBook(book) {
  const body = bookBody(book);
  return book.id ? put(`/books/${book.id}`, body) : post('/books', body);
}

/** Deleting a book also deletes its readings (done by the API). Returns how many were removed. */
export async function deleteBook(id) {
  const readings = await getReadingsByBook(id);
  await del(`/books/${id}`);
  return { deletedReadings: readings.length };
}

/* ------------------------------------------------------------------ readings */

export async function getReadings() {
  return get('/readings');
}

export async function getReadingsByBook(bookId) {
  return get(`/books/${bookId}/readings`);
}

export async function saveReading(reading) {
  const body = readingBody(reading);
  return reading.id
    ? put(`/readings/${reading.id}`, body)
    : post(`/books/${reading.bookId}/readings`, body);
}

export async function deleteReading(id) {
  await del(`/readings/${id}`);
}

/* ------------------------------------------------------------------ everything at once & reset */

/** Convenience for views that need the whole picture. Built only from the public async functions above. */
export async function loadAll() {
  const [countries, authors, themes, books, readings] = await Promise.all([
    getCountries(), getAuthors(), getThemes(), getBooks(), getReadings(),
  ]);
  return { countries, authors, themes, books, readings };
}

/** FR-07: the API deletes all data and loads seed.json again (records come back with new IDs). */
export async function resetData() {
  await post('/reset');
}
