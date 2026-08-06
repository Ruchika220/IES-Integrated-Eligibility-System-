import { supabase, DOCUMENTS_BUCKET } from './supabaseClient';

const MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB
const sanitizeFileName = (name) => name.replace(/[^a-zA-Z0-9._-]/g, '_');

const buildPath = (applicationNumber, docTypeKey, fileName) =>
  `${applicationNumber}/${docTypeKey}-${Date.now()}-${sanitizeFileName(fileName)}`;

const parseDocTypeKey = (storedFileName) => {
  const match = storedFileName.match(/^(.+)-\d{13}-/);
  return match ? match[1] : null;
};

export const documentStorageAPI = {
  async uploadDocument(applicationNumber, docTypeKey, file) {
    if (!applicationNumber) throw new Error('applicationNumber is required.');
    if (file.size > MAX_FILE_SIZE_BYTES) throw new Error('File is too large. Max 10 MB.');

    const existing = await documentStorageAPI.listDocuments(applicationNumber);
    const toRemove = existing
      .filter((f) => parseDocTypeKey(f.name) === docTypeKey)
      .map((f) => `${applicationNumber}/${f.name}`);
    if (toRemove.length > 0) await supabase.storage.from(DOCUMENTS_BUCKET).remove(toRemove);

    const path = buildPath(applicationNumber, docTypeKey, file.name);
    const { data, error } = await supabase.storage.from(DOCUMENTS_BUCKET).upload(path, file, { upsert: false });
    if (error) throw error;
    return data;
  },

  async listDocuments(applicationNumber) {
    if (!applicationNumber) return [];
    const { data, error } = await supabase.storage.from(DOCUMENTS_BUCKET).list(applicationNumber, {
      sortBy: { column: 'created_at', order: 'desc' },
    });
    if (error) throw error;
    return (data || []).filter((f) => f.name && !f.name.startsWith('.'));
  },

  async listDocumentsByType(applicationNumber) {
    const files = await documentStorageAPI.listDocuments(applicationNumber);
    const byType = {};
    for (const file of files) {
      const key = parseDocTypeKey(file.name);
      if (key) byType[key] = file;
    }
    return byType;
  },

  async deleteDocument(applicationNumber, storedFileName) {
    const { error } = await supabase.storage.from(DOCUMENTS_BUCKET).remove([`${applicationNumber}/${storedFileName}`]);
    if (error) throw error;
  },

  async getSignedUrl(applicationNumber, storedFileName, expiresInSeconds = 3600) {
    const { data, error } = await supabase.storage
      .from(DOCUMENTS_BUCKET)
      .createSignedUrl(`${applicationNumber}/${storedFileName}`, expiresInSeconds);
    if (error) throw error;
    return data.signedUrl;
  },
};