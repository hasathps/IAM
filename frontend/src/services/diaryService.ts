import authService from './authService';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

export interface DiaryEntry {
  id: string;
  userId: string;
  date: string;
  title: string;
  content: string;
  photoUrls: string[];
  skillsDemonstrated: string[];
  weaknessesIdentified: string[];
  moodAnalysis: string;
  summary: string;
  positivityScore: number;
  emoji: string;
  tags: string[];
  createdAt: string;
  updatedAt: string;
}

export interface DiaryRequest {
  date: string;
  title: string;
  content: string;
  photoUrls: string[];
  emoji: string;
  tags: string[];
}

export interface DiaryStats {
  totalEntries: number;
  currentStreak: number;
  thisMonthEntries: number;
  averagePositivityScore: number;
  topSkills: string[];
  topWeaknesses: string[];
  moodDistribution: Record<string, number>;
  recentEntryDates: string[];
}

class DiaryService {
  private async getAuthHeaders() {
    const token = authService.getToken();
    if (!token) {
      throw new Error('No authentication token found. Please log in again.');
    }
    return {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    };
  }

  async createDiaryEntry(entry: DiaryRequest): Promise<DiaryEntry> {
    const response = await fetch(`${API_BASE_URL}/diary/entry`, {
      method: 'POST',
      headers: await this.getAuthHeaders(),
      body: JSON.stringify(entry),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to create diary entry');
    }

    return response.json();
  }

  async getAllDiaryEntries(): Promise<DiaryEntry[]> {
    const response = await fetch(`${API_BASE_URL}/diary/entries`, {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch diary entries');
    }

    return response.json();
  }

  async getDiaryEntryByDate(date?: string): Promise<DiaryEntry | null> {
    const dateParam = date ? `?date=${date}` : '';
    const response = await fetch(`${API_BASE_URL}/diary/entry${dateParam}`, {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch diary entry');
    }

    return response.json();
  }

  async getDiaryEntriesByDate(date: string): Promise<DiaryEntry[]> {
    const response = await fetch(`${API_BASE_URL}/diary/entries/date?date=${date}`, {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch diary entries');
    }

    return response.json();
  }

  async getDiaryEntriesByDateRange(startDate: string, endDate: string): Promise<DiaryEntry[]> {
    const response = await fetch(`${API_BASE_URL}/diary/entries/range?startDate=${startDate}&endDate=${endDate}`, {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch diary entries');
    }

    return response.json();
  }

  async updateDiaryEntry(id: string, entry: DiaryRequest): Promise<DiaryEntry> {
    const response = await fetch(`${API_BASE_URL}/diary/entry/${id}`, {
      method: 'PUT',
      headers: await this.getAuthHeaders(),
      body: JSON.stringify(entry),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to update diary entry');
    }

    return response.json();
  }

  async deleteDiaryEntry(id: string): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/diary/entry/${id}`, {
      method: 'DELETE',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to delete diary entry');
    }
  }

  async getDiaryStats(): Promise<DiaryStats> {
    const response = await fetch(`${API_BASE_URL}/diary/stats`, {
      method: 'GET',
      headers: await this.getAuthHeaders(),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to fetch diary stats');
    }

    return response.json();
  }

  // Helper method to upload photos
  async uploadPhoto(file: File): Promise<string> {
    const formData = new FormData();
    formData.append('file', file);

    const token = authService.getToken();
    if (!token) {
      throw new Error('No authentication token found. Please log in again.');
    }

    const response = await fetch(`${API_BASE_URL}/upload/photo`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
      },
      body: formData,
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message || 'Failed to upload photo');
    }

    const result = await response.json();
    // Return full URL for the uploaded image
    return `${API_BASE_URL.replace('/api', '')}${result.url}`;
  }
}

export const diaryService = new DiaryService();
