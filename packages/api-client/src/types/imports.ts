export type ImportJobStatus = 'QUEUED' | 'PROCESSING' | 'DONE' | 'FAILED'

export interface ImportJobResponse {
  id: number
  status: ImportJobStatus
  originalFilename: string
  totalRows: number
  importedRows: number
  failedRows: number
  errorMessage?: string
  createdAt: string
  completedAt?: string
}
