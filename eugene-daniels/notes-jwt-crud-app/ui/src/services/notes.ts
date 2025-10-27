import { Note, PageNote } from '../types';
import { apiRequest } from './api';

interface GetNotesParams {
  search?: string;
  tag?: string;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDir?: string;
}

export const notesService = {
  async getNotes(params: GetNotesParams = {}): Promise<PageNote> {
    const queryParams = new URLSearchParams();
    if (params.search) queryParams.append('search', params.search);
    if (params.tag) queryParams.append('tag', params.tag);
    if (params.page !== undefined) queryParams.append('page', params.page.toString());
    if (params.size !== undefined) queryParams.append('size', params.size.toString());
    if (params.sortBy) queryParams.append('sortBy', params.sortBy);
    if (params.sortDir) queryParams.append('sortDir', params.sortDir);

    const query = queryParams.toString();
    return apiRequest<PageNote>(`/api/notes${query ? `?${query}` : ''}`);
  },

  async getNoteById(id: number): Promise<Note> {
    return apiRequest<Note>(`/api/notes/${id}`);
  },

  async createNote(note: Note): Promise<Note> {
    return apiRequest<Note>('/api/notes', {
      method: 'POST',
      body: JSON.stringify(note),
    });
  },

  async updateNote(id: number, note: Note, version: number): Promise<Note> {
    return apiRequest<Note>(`/api/notes/${id}?version=${version}`, {
      method: 'PUT',
      body: JSON.stringify(note),
    });
  },

  async deleteNote(id: number): Promise<void> {
    return apiRequest<void>(`/api/notes/${id}`, {
      method: 'DELETE',
    });
  },

  async restoreNote(id: number): Promise<void> {
    return apiRequest<void>(`/api/notes/${id}/restore`, {
      method: 'POST',
    });
  },
};
