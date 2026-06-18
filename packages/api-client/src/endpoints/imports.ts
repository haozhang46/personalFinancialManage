import { get, upload } from '../client'
import type { ImportJobResponse } from '../types'

export function uploadWeChatCsv(file: File) {
  const fd = new FormData()
  fd.append('file', file)
  return upload<ImportJobResponse>('/imports/wechat', fd)
}

export function getImportJob(id: number) { return get<ImportJobResponse>(`/imports/jobs/${id}`) }
