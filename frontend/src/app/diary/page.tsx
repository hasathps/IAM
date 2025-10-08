'use client'

import { useEffect, useState } from 'react'
import { useRouter } from 'next/navigation'
import { useAuthStore } from '@/store/authStore'
import Navbar from '@/components/Navbar'
import { diaryService, DiaryEntry, DiaryRequest, DiaryStats } from '@/services/diaryService'

export default function DiaryPage() {
  const router = useRouter()
  const { isAuthenticated } = useAuthStore()
  
  const [stats, setStats] = useState<DiaryStats | null>(null)
  const [entries, setEntries] = useState<DiaryEntry[]>([])
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0])
  const [currentDateEntries, setCurrentDateEntries] = useState<DiaryEntry[]>([])
  const [isLoading, setIsLoading] = useState(false)
  const [isSaving, setIsSaving] = useState(false)
  const [showEntryForm, setShowEntryForm] = useState(false)
  const [selectedEntryForDetails, setSelectedEntryForDetails] = useState<DiaryEntry | null>(null)
  const [showDetailsModal, setShowDetailsModal] = useState(false)
  const [editingEntryId, setEditingEntryId] = useState<string | null>(null)
  const [deletingEntryId, setDeletingEntryId] = useState<string | null>(null)
  
  // Form state
  const [formData, setFormData] = useState({
    title: '',
    content: '',
    emoji: '📝',
    tags: [] as string[],
    photoUrls: [] as string[]
  })
  
  const [newTag, setNewTag] = useState('')
  const [selectedFiles, setSelectedFiles] = useState<File[]>([])

  useEffect(() => {
    if (!isAuthenticated) {
      router.push('/login')
    } else {
      loadData()
    }
  }, [isAuthenticated, router])

  const loadData = async () => {
    setIsLoading(true)
    try {
      const [statsData, entriesData, dateEntries] = await Promise.all([
        diaryService.getDiaryStats(),
        diaryService.getAllDiaryEntries(),
        diaryService.getDiaryEntriesByDate(selectedDate)
      ])
      
      setStats(statsData)
      setEntries(entriesData)
      setCurrentDateEntries(dateEntries || [])
      
      // Clear form for new entry
      setFormData({
        title: '',
        content: '',
        emoji: '📝',
        tags: [],
        photoUrls: []
      })
      setSelectedFiles([])
    } catch (error) {
      console.error('Error loading diary data:', error)
    } finally {
      setIsLoading(false)
    }
  }

  const handleDateChange = async (date: string) => {
    setSelectedDate(date)
    try {
      const dateEntries = await diaryService.getDiaryEntriesByDate(date)
      setCurrentDateEntries(dateEntries || [])
      
      // Always clear form for new entry
      setFormData({
        title: '',
        content: '',
        emoji: '📝',
        tags: [],
        photoUrls: []
      })
      setSelectedFiles([])
    } catch (error) {
      console.error('Error loading entries for date:', error)
      setCurrentDateEntries([])
      // On error, also clear the form
      setFormData({
        title: '',
        content: '',
        emoji: '📝',
        tags: [],
        photoUrls: []
      })
      setSelectedFiles([])
    }
  }

  const handleSave = async () => {
    setIsSaving(true)
    try {
      const diaryRequest: DiaryRequest = {
        date: selectedDate,
        title: formData.title,
        content: formData.content,
        emoji: formData.emoji,
        tags: formData.tags,
        photoUrls: formData.photoUrls
      }

      if (editingEntryId) {
        // Update existing entry
        await diaryService.updateDiaryEntry(editingEntryId, diaryRequest)
      } else {
        // Create new entry
        await diaryService.createDiaryEntry(diaryRequest)
      }
      
      await loadData()
      setShowEntryForm(false)
      setEditingEntryId(null)
      alert('Diary entry saved successfully! 🤖 AI analysis will be available shortly.')
    } catch (error: any) {
      console.error('Error saving diary entry:', error)
      const errorMessage = error.message || 'Error saving diary entry. Please try again.'
      alert(errorMessage)
      
      // If it's an authentication error, redirect to login
      if (errorMessage.includes('authentication') || errorMessage.includes('token')) {
        router.push('/login')
      }
    } finally {
      setIsSaving(false)
    }
  }

  const handleFileUpload = async (files: FileList) => {
    const fileArray = Array.from(files)
    setSelectedFiles(prev => [...prev, ...fileArray])
    
    try {
      // Upload files to the server
      const uploadPromises = fileArray.map(file => diaryService.uploadPhoto(file))
      const newUrls = await Promise.all(uploadPromises)
      
      setFormData(prev => ({
        ...prev,
        photoUrls: [...prev.photoUrls, ...newUrls]
      }))
    } catch (error: any) {
      console.error('Error uploading photos:', error)
      const errorMessage = error.message || 'Error uploading photos. Please try again.'
      alert(errorMessage)
      
      // If it's an authentication error, redirect to login
      if (errorMessage.includes('authentication') || errorMessage.includes('token')) {
        router.push('/login')
      }
    }
  }

  const removePhoto = (index: number) => {
    setFormData(prev => ({
      ...prev,
      photoUrls: prev.photoUrls.filter((_, i) => i !== index)
    }))
  }

  const addTag = () => {
    if (newTag.trim() && !formData.tags.includes(newTag.trim())) {
      setFormData(prev => ({
        ...prev,
        tags: [...prev.tags, newTag.trim()]
      }))
      setNewTag('')
    }
  }

  const removeTag = (tagToRemove: string) => {
    setFormData(prev => ({
      ...prev,
      tags: prev.tags.filter(tag => tag !== tagToRemove)
    }))
  }

  const emojiOptions = ['📝', '😊', '😢', '😴', '🎉', '💪', '🧠', '❤️', '🌟', '🎯', '🌈', '🔥']

  const showEntryDetails = (entry: DiaryEntry) => {
    setSelectedEntryForDetails(entry)
    setShowDetailsModal(true)
  }

  const closeDetailsModal = () => {
    setShowDetailsModal(false)
    setSelectedEntryForDetails(null)
  }

  const handleDeleteEntry = async (entryId: string) => {
    if (!confirm('Are you sure you want to delete this entry? This action cannot be undone.')) {
      return
    }

    setDeletingEntryId(entryId)
    try {
      await diaryService.deleteDiaryEntry(entryId)
      await loadData()
      alert('Diary entry deleted successfully!')
    } catch (error: any) {
      console.error('Error deleting diary entry:', error)
      const errorMessage = error.message || 'Error deleting diary entry. Please try again.'
      alert(errorMessage)
      
      // If it's an authentication error, redirect to login
      if (errorMessage.includes('authentication') || errorMessage.includes('token')) {
        router.push('/login')
      }
    } finally {
      setDeletingEntryId(null)
    }
  }

  if (!isAuthenticated) {
    return null
  }

  return (
    <div className="min-h-screen bg-white relative">
      {/* Blue accent strips */}
      <div className="absolute top-0 left-0 w-full h-1 shine-gradient"></div>
      <div className="absolute top-40 right-0 w-1 h-64 shine-gradient opacity-50"></div>
      
      <Navbar />

      <main className="max-w-7xl mx-auto py-8 sm:px-6 lg:px-8">
        <div className="px-4">
          {/* Header */}
          <div className="mb-8">
            <h1 className="text-4xl font-extrabold bg-gradient-to-r from-primary-600 to-primary-500 bg-clip-text text-transparent">
              Personal Diary
            </h1>
            <p className="mt-2 text-gray-600 text-lg">Write your thoughts, add photos, and let AI analyze your daily journey</p>
          </div>

          {/* Stats Cards */}
          {stats && (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div className="bg-white rounded-xl shadow-xl p-6 border-l-4 border-indigo-500">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 font-semibold">Total Entries</p>
                    <p className="text-3xl font-bold text-indigo-600 mt-2">{stats.totalEntries}</p>
                </div>
                <div className="h-12 w-12 bg-indigo-100 rounded-xl flex items-center justify-center">
                  <svg className="h-6 w-6 text-indigo-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                  </svg>
                </div>
              </div>
            </div>

            <div className="bg-white rounded-xl shadow-xl p-6 border-l-4 border-purple-500">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 font-semibold">Current Streak</p>
                    <p className="text-3xl font-bold text-purple-600 mt-2">{stats.currentStreak} days</p>
                </div>
                <div className="h-12 w-12 bg-purple-100 rounded-xl flex items-center justify-center">
                  <svg className="h-6 w-6 text-purple-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
                  </svg>
                </div>
              </div>
            </div>

            <div className="bg-white rounded-xl shadow-xl p-6 border-l-4 border-primary-500">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 font-semibold">This Month</p>
                    <p className="text-3xl font-bold text-primary-600 mt-2">{stats.thisMonthEntries}</p>
                </div>
                <div className="h-12 w-12 shine-gradient rounded-xl flex items-center justify-center">
                  <svg className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                  </svg>
                </div>
              </div>
            </div>

            </div>
          )}

          {/* Date Selector and Entry Form */}
          <div className="bg-white rounded-xl shadow-xl p-6 mb-6 border-t-4 border-primary-500">
            <div className="flex items-center justify-between mb-6">
              <h2 className="text-xl font-bold text-gray-800">Daily Entry</h2>
              <div className="flex items-center gap-4">
                <input
                  type="date"
                  value={selectedDate}
                  onChange={(e) => handleDateChange(e.target.value)}
                  className="px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                />
                <button
                  onClick={() => {
                    if (showEntryForm) {
                      setShowEntryForm(false)
                      setEditingEntryId(null)
                    } else {
                      setEditingEntryId(null)
                      setShowEntryForm(true)
                    }
                  }}
                  className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
                >
                  {showEntryForm ? 'Cancel' : 'Write Entry'}
                </button>
              </div>
            </div>

            {showEntryForm && (
              <div className="space-y-6">
                {/* Form Header */}
                <div className="flex items-center justify-between">
                  <h3 className="text-lg font-semibold text-gray-800">
                    {editingEntryId ? '✏️ Edit Entry' : '📝 New Entry'}
                  </h3>
                  <span className="text-sm text-gray-500">
                    {new Date(selectedDate).toLocaleDateString('en-US', { 
                      weekday: 'long', 
                      year: 'numeric', 
                      month: 'long', 
                      day: 'numeric' 
                    })}
                  </span>
                </div>
                
                {/* Emoji and Title */}
                <div className="flex items-center gap-4">
                  <select
                    value={formData.emoji}
                    onChange={(e) => setFormData(prev => ({ ...prev, emoji: e.target.value }))}
                    className="text-2xl bg-gray-50 border border-gray-300 rounded-lg p-2"
                  >
                    {emojiOptions.map(emoji => (
                      <option key={emoji} value={emoji}>{emoji}</option>
                    ))}
                  </select>
                  <input
                    type="text"
                    placeholder="Entry title..."
                    value={formData.title}
                    onChange={(e) => setFormData(prev => ({ ...prev, title: e.target.value }))}
                    className="flex-1 px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                  />
                </div>

                {/* Content */}
                <textarea
                  placeholder="Write your thoughts here... Use emojis to express yourself! 😊"
                  value={formData.content}
                  onChange={(e) => setFormData(prev => ({ ...prev, content: e.target.value }))}
                  rows={20}
                  className="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent resize-none min-h-[300px]"
                />

                {/* Photo Upload */}
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Add Photos</label>
                  <input
                    type="file"
                    multiple
                    accept="image/*"
                    onChange={(e) => e.target.files && handleFileUpload(e.target.files)}
                    className="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-semibold file:bg-primary-50 file:text-primary-700 hover:file:bg-primary-100"
                  />
                  {formData.photoUrls.length > 0 && (
                    <div className="mt-4 grid grid-cols-3 gap-4">
                      {formData.photoUrls.map((url, index) => (
                        <div key={index} className="relative">
                          <img src={url} alt={`Photo ${index + 1}`} className="w-full h-32 object-cover rounded-lg" />
                          <button
                            onClick={() => removePhoto(index)}
                            className="absolute top-2 right-2 bg-red-500 text-white rounded-full w-6 h-6 flex items-center justify-center text-sm hover:bg-red-600"
                          >
                            ×
                          </button>
                        </div>
                      ))}
                    </div>
                  )}
                </div>

                {/* Tags */}
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">Tags</label>
                  <div className="flex gap-2 mb-2">
                    <input
                      type="text"
                      placeholder="Add a tag..."
                      value={newTag}
                      onChange={(e) => setNewTag(e.target.value)}
                      onKeyPress={(e) => e.key === 'Enter' && addTag()}
                      className="flex-1 px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
                    />
                    <button
                      onClick={addTag}
                      className="px-4 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors"
                    >
                      Add
                    </button>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    {formData.tags.map((tag, index) => (
                      <span
                        key={index}
                        className="inline-flex items-center gap-1 px-3 py-1 bg-primary-100 text-primary-800 rounded-full text-sm"
                      >
                        {tag}
                        <button
                          onClick={() => removeTag(tag)}
                          className="text-primary-600 hover:text-primary-800"
                        >
                          ×
                        </button>
                      </span>
                    ))}
                  </div>
                </div>

                {/* Save Button */}
                <div className="flex justify-end">
                  <button
                    onClick={handleSave}
                    disabled={isSaving}
                    className="px-6 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors disabled:opacity-50"
                  >
                    {isSaving ? 'Saving...' : (editingEntryId ? 'Update Entry' : 'Save Entry')}
                  </button>
                </div>
              </div>
            )}

            {/* Entries for Selected Date */}
            {!showEntryForm && currentDateEntries.length > 0 && (
              <div className="mt-6">
                <h3 className="text-lg font-semibold text-gray-800 mb-4">
                  📅 Entries for {new Date(selectedDate).toLocaleDateString('en-US', { 
                    weekday: 'long', 
                    year: 'numeric', 
                    month: 'long', 
                    day: 'numeric' 
                  })}
                </h3>
                <div className="space-y-4">
                  {currentDateEntries.map((entry) => (
                    <div key={entry.id} className="p-4 bg-gray-50 rounded-lg border border-gray-200">
                      <div className="flex items-center justify-between mb-3">
                        <div className="flex items-center gap-3">
                          <span className="text-xl">{entry.emoji}</span>
                          <h4 className="font-semibold text-gray-900">{entry.title || 'Untitled Entry'}</h4>
                          <span className="text-sm text-gray-500">
                            {new Date(entry.createdAt).toLocaleTimeString()}
                          </span>
                        </div>
                        <div className="flex gap-2">
                          <button
                            onClick={() => showEntryDetails(entry)}
                            className="px-3 py-1 text-xs bg-primary-100 text-primary-700 rounded-full hover:bg-primary-200 transition-colors"
                          >
                            View Details
                          </button>
                          <button
                            onClick={() => {
                              // Load entry for editing
                              setFormData({
                                title: entry.title || '',
                                content: entry.content || '',
                                emoji: entry.emoji || '📝',
                                tags: entry.tags || [],
                                photoUrls: entry.photoUrls || []
                              })
                              setEditingEntryId(entry.id)
                              setShowEntryForm(true)
                            }}
                            className="px-3 py-1 text-xs bg-gray-100 text-gray-700 rounded-full hover:bg-gray-200 transition-colors"
                          >
                            Edit
                          </button>
                          <button
                            onClick={() => handleDeleteEntry(entry.id)}
                            disabled={deletingEntryId === entry.id}
                            className="px-3 py-1 text-xs bg-red-100 text-red-700 rounded-full hover:bg-red-200 transition-colors disabled:opacity-50"
                          >
                            {deletingEntryId === entry.id ? 'Deleting...' : 'Delete'}
                          </button>
                        </div>
                      </div>
                      
                      <p className="text-gray-600 text-sm mb-3 line-clamp-3">
                        {entry.content.substring(0, 200)}...
                      </p>
                      
                      {/* AI Analysis Preview */}
                      {entry.skillsDemonstrated && entry.skillsDemonstrated.length > 0 && (
                        <div className="bg-gradient-to-r from-blue-50 to-purple-50 rounded-lg p-3 border border-blue-200">
                          <div className="flex items-center gap-2 mb-2">
                            <span className="text-sm">🤖</span>
                            <h5 className="text-sm font-medium text-gray-800">AI Analysis</h5>
                          </div>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-xs">
                            <div>
                              <span className="text-green-700 font-medium">Skills: </span>
                              <span className="text-gray-600">
                                {entry.skillsDemonstrated.slice(0, 2).join(', ')}
                                {entry.skillsDemonstrated.length > 2 && '...'}
                              </span>
                            </div>
                            <div>
                              <span className="text-orange-700 font-medium">Growth: </span>
                              <span className="text-gray-600">
                                {entry.weaknessesIdentified?.slice(0, 2).join(', ')}
                                {entry.weaknessesIdentified && entry.weaknessesIdentified.length > 2 && '...'}
                              </span>
                            </div>
                          </div>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            )}
            
            {/* No entries message */}
            {!showEntryForm && currentDateEntries.length === 0 && (
              <div className="mt-6 text-center py-8 text-gray-500">
                <span className="text-4xl mb-4 block">📝</span>
                <p>No entries for this date yet. Start writing your first entry!</p>
              </div>
            )}
          </div>

           {/* Recent Entries */}
           <div className="bg-white rounded-xl shadow-xl p-6 border-t-4 border-primary-500">
            <h2 className="text-xl font-bold text-gray-800 mb-4">Recent Entries</h2>
            <div className="space-y-4">
               {entries.slice(0, 5).map((entry) => (
                 <div
                   key={entry.id}
                   className="p-4 bg-gray-50 rounded-lg border border-gray-200 hover:border-primary-300 transition-colors"
                 >
                  <div className="flex items-center justify-between mb-2">
                     <div className="flex items-center gap-2">
                       <span className="text-xl">{entry.emoji}</span>
                       <h3 className="font-semibold text-gray-900">{entry.title || 'Untitled Entry'}</h3>
                     </div>
                     <div className="flex items-center gap-2">
                       <span className="text-sm text-gray-500">{new Date(entry.date).toLocaleDateString()}</span>
                       <button
                         onClick={(e) => {
                           e.stopPropagation()
                           showEntryDetails(entry)
                         }}
                         className="px-3 py-1 text-xs bg-primary-100 text-primary-700 rounded-full hover:bg-primary-200 transition-colors"
                       >
                         More Details
                       </button>
                     </div>
                  </div>
                  <p className="text-gray-600 text-sm line-clamp-2">
                     {entry.content.substring(0, 150)}...
                   </p>
                   {entry.photoUrls && entry.photoUrls.length > 0 && (
                     <div className="mt-2 flex gap-2">
                       {entry.photoUrls.slice(0, 3).map((url, index) => (
                         <img key={index} src={url} alt={`Photo ${index + 1}`} className="w-12 h-12 object-cover rounded" />
                       ))}
                       {entry.photoUrls.length > 3 && (
                         <div className="w-12 h-12 bg-gray-200 rounded flex items-center justify-center text-xs text-gray-500">
                           +{entry.photoUrls.length - 3}
                         </div>
                       )}
                     </div>
                   )}
                   <div className="mt-3 flex gap-2">
                     <button
                       onClick={() => {
                         setSelectedDate(entry.date)
                         setFormData({
                           title: entry.title || '',
                           content: entry.content || '',
                           emoji: entry.emoji || '📝',
                           tags: entry.tags || [],
                           photoUrls: entry.photoUrls || []
                         })
                         setEditingEntryId(entry.id)
                         setShowEntryForm(true)
                       }}
                       className="px-3 py-1 text-xs bg-gray-100 text-gray-700 rounded-full hover:bg-gray-200 transition-colors"
                     >
                       Edit Entry
                     </button>
                     <button
                       onClick={() => handleDeleteEntry(entry.id)}
                       disabled={deletingEntryId === entry.id}
                       className="px-3 py-1 text-xs bg-red-100 text-red-700 rounded-full hover:bg-red-200 transition-colors disabled:opacity-50"
                     >
                       {deletingEntryId === entry.id ? 'Deleting...' : 'Delete'}
                     </button>
                     {entry.skillsDemonstrated && entry.skillsDemonstrated.length > 0 && (
                       <span className="px-2 py-1 text-xs bg-green-100 text-green-700 rounded-full">
                         AI Analyzed
                       </span>
                     )}
                   </div>
                 </div>
               ))}
               {entries.length === 0 && (
                 <div className="text-center py-8 text-gray-500">
                   <span className="text-4xl mb-4 block">📝</span>
                   <p>No diary entries yet. Start writing your first entry!</p>
                 </div>
               )}
             </div>
           </div>
        </div>
      </main>

      {/* Entry Details Modal */}
      {showDetailsModal && selectedEntryForDetails && (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-xl shadow-2xl max-w-4xl w-full max-h-[90vh] overflow-y-auto">
            <div className="p-6">
              {/* Modal Header */}
              <div className="flex items-center justify-between mb-6">
                <div className="flex items-center gap-3">
                  <span className="text-3xl">{selectedEntryForDetails.emoji}</span>
                  <div>
                    <h2 className="text-2xl font-bold text-gray-900">
                      {selectedEntryForDetails.title || 'Untitled Entry'}
                    </h2>
                    <p className="text-gray-600">
                      {new Date(selectedEntryForDetails.date).toLocaleDateString('en-US', { 
                        weekday: 'long', 
                        year: 'numeric', 
                        month: 'long', 
                        day: 'numeric' 
                      })}
                    </p>
                  </div>
                </div>
                <button
                  onClick={closeDetailsModal}
                  className="p-2 text-gray-400 hover:text-gray-600 hover:bg-gray-100 rounded-lg transition-colors"
                >
                  <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                  </svg>
                </button>
              </div>

              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                {/* Left Column - Entry Content */}
                <div className="space-y-6">
                  {/* Full Content */}
                  <div>
                    <h3 className="text-lg font-semibold text-gray-800 mb-3">📝 Full Entry</h3>
                    <div className="bg-gray-50 rounded-lg p-4 max-h-64 overflow-y-auto">
                      <p className="text-gray-700 whitespace-pre-wrap">{selectedEntryForDetails.content}</p>
                    </div>
                  </div>

                  {/* Photos */}
                  {selectedEntryForDetails.photoUrls && selectedEntryForDetails.photoUrls.length > 0 && (
                    <div>
                      <h3 className="text-lg font-semibold text-gray-800 mb-3">📸 Photos</h3>
                      <div className="grid grid-cols-2 gap-4">
                        {selectedEntryForDetails.photoUrls.map((url, index) => (
                          <div key={index} className="relative">
                            <img 
                              src={url} 
                              alt={`Photo ${index + 1}`} 
                              className="w-full h-32 object-cover rounded-lg"
                            />
                          </div>
                        ))}
                      </div>
                    </div>
                  )}

                  {/* Tags */}
                  {selectedEntryForDetails.tags && selectedEntryForDetails.tags.length > 0 && (
                    <div>
                      <h3 className="text-lg font-semibold text-gray-800 mb-3">🏷️ Tags</h3>
                      <div className="flex flex-wrap gap-2">
                        {selectedEntryForDetails.tags.map((tag, index) => (
                          <span
                            key={index}
                            className="px-3 py-1 bg-primary-100 text-primary-800 rounded-full text-sm"
                          >
                            {tag}
                          </span>
                        ))}
                      </div>
                    </div>
                  )}
                </div>

                {/* Right Column - AI Analysis */}
                <div className="space-y-6">
                  {/* AI Analysis Header */}
                  <div className="bg-gradient-to-r from-blue-50 to-purple-50 rounded-lg p-4 border border-blue-200">
                    <div className="flex items-center gap-2 mb-2">
                      <span className="text-2xl">🤖</span>
                      <h3 className="text-lg font-semibold text-gray-800">AI Analysis & Recommendations</h3>
                    </div>
                    {selectedEntryForDetails.positivityScore && (
                      <div className="flex items-center gap-2">
                        <span className="text-sm text-gray-600">Positivity Score:</span>
                        <div className="flex-1 bg-gray-200 rounded-full h-2">
                          <div 
                            className="bg-gradient-to-r from-green-400 to-green-600 h-2 rounded-full"
                            style={{ width: `${selectedEntryForDetails.positivityScore * 100}%` }}
                          ></div>
                        </div>
                        <span className="text-sm font-medium text-gray-700">
                          {(selectedEntryForDetails.positivityScore * 100).toFixed(0)}%
                        </span>
                      </div>
                    )}
                  </div>

                  {/* Skills Demonstrated */}
                  {selectedEntryForDetails.skillsDemonstrated && selectedEntryForDetails.skillsDemonstrated.length > 0 && (
                    <div>
                      <h4 className="font-semibold text-green-700 mb-3 flex items-center gap-2">
                        <span>✨</span>
                        Skills Demonstrated
                      </h4>
                      <div className="space-y-2">
                        {selectedEntryForDetails.skillsDemonstrated.map((skill, index) => (
                          <div key={index} className="flex items-center gap-2 p-3 bg-green-50 rounded-lg border border-green-200">
                            <span className="text-green-600">✓</span>
                            <span className="text-gray-700">{skill}</span>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}

                  {/* Areas for Growth */}
                  {selectedEntryForDetails.weaknessesIdentified && selectedEntryForDetails.weaknessesIdentified.length > 0 && (
                    <div>
                      <h4 className="font-semibold text-orange-700 mb-3 flex items-center gap-2">
                        <span>🎯</span>
                        Areas for Growth
                      </h4>
                      <div className="space-y-2">
                        {selectedEntryForDetails.weaknessesIdentified.map((weakness, index) => (
                          <div key={index} className="flex items-center gap-2 p-3 bg-orange-50 rounded-lg border border-orange-200">
                            <span className="text-orange-600">📈</span>
                            <span className="text-gray-700">{weakness}</span>
                </div>
              ))}
            </div>
          </div>
                  )}

                  {/* Mood Analysis */}
                  {selectedEntryForDetails.moodAnalysis && (
                    <div>
                      <h4 className="font-semibold text-purple-700 mb-3 flex items-center gap-2">
                        <span>😊</span>
                        Mood Analysis
                      </h4>
                      <div className="p-3 bg-purple-50 rounded-lg border border-purple-200">
                        <p className="text-gray-700">{selectedEntryForDetails.moodAnalysis}</p>
                      </div>
                    </div>
                  )}

                  {/* Summary */}
                  {selectedEntryForDetails.summary && (
                    <div>
                      <h4 className="font-semibold text-blue-700 mb-3 flex items-center gap-2">
                        <span>📝</span>
                        Daily Summary
                      </h4>
                      <div className="p-3 bg-blue-50 rounded-lg border border-blue-200">
                        <p className="text-gray-700">{selectedEntryForDetails.summary}</p>
                      </div>
                    </div>
                  )}

                  {/* Recommendations */}
                  <div>
                    <h4 className="font-semibold text-indigo-700 mb-3 flex items-center gap-2">
                      <span>💡</span>
                      Personalized Recommendations
                    </h4>
                    <div className="space-y-2">
                      {selectedEntryForDetails.skillsDemonstrated && selectedEntryForDetails.skillsDemonstrated.length > 0 && (
                        <div className="p-3 bg-indigo-50 rounded-lg border border-indigo-200">
                          <p className="text-sm text-gray-700">
                            <strong>Keep it up!</strong> You're showing great {selectedEntryForDetails.skillsDemonstrated[0].toLowerCase()}. 
                            Consider building on this strength in future entries.
                          </p>
                        </div>
                      )}
                      {selectedEntryForDetails.weaknessesIdentified && selectedEntryForDetails.weaknessesIdentified.length > 0 && (
                        <div className="p-3 bg-indigo-50 rounded-lg border border-indigo-200">
                          <p className="text-sm text-gray-700">
                            <strong>Growth opportunity:</strong> Focus on {selectedEntryForDetails.weaknessesIdentified[0].toLowerCase()} 
                            in your next entries to continue your personal development journey.
                          </p>
            </div>
                      )}
                      {selectedEntryForDetails.positivityScore && selectedEntryForDetails.positivityScore < 0.5 && (
                        <div className="p-3 bg-indigo-50 rounded-lg border border-indigo-200">
                          <p className="text-sm text-gray-700">
                            <strong>Self-care tip:</strong> Consider adding more positive activities to your routine. 
                            Small daily wins can significantly boost your mood and outlook.
                          </p>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              </div>

              {/* Modal Footer */}
              <div className="mt-6 flex justify-between">
                <button
                  onClick={() => {
                    handleDeleteEntry(selectedEntryForDetails.id)
                    closeDetailsModal()
                  }}
                  disabled={deletingEntryId === selectedEntryForDetails.id}
                  className="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors disabled:opacity-50"
                  title="Delete Entry"
                >
                  {deletingEntryId === selectedEntryForDetails.id ? (
                    <span className="text-sm">Deleting...</span>
                  ) : (
                    <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                    </svg>
                  )}
                </button>
                <div className="flex gap-3">
                  <button
                    onClick={() => {
                      setSelectedDate(selectedEntryForDetails.date)
                      setFormData({
                        title: selectedEntryForDetails.title || '',
                        content: selectedEntryForDetails.content || '',
                        emoji: selectedEntryForDetails.emoji || '📝',
                        tags: selectedEntryForDetails.tags || [],
                        photoUrls: selectedEntryForDetails.photoUrls || []
                      })
                      setEditingEntryId(selectedEntryForDetails.id)
                      setShowEntryForm(true)
                      closeDetailsModal()
                    }}
                    className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 transition-colors"
                  >
                    Edit Entry
                  </button>
                  <button
                    onClick={closeDetailsModal}
                    className="px-4 py-2 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition-colors"
                  >
                    Close
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

