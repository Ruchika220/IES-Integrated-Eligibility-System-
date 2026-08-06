import axiosInstance from './axios';

// ===================== AUTH SERVICE =====================

export const authAPI = {
  // Login for all 3 roles (Admin, Case Worker, Citizen)
  login: (data) => axiosInstance.post('/auth/login', data),

  // Citizen self-registration
  registerCitizen: (data) => axiosInstance.post('/auth/citizen', data),

  // Admin registers a Case Worker / Admin (ADMIN only)
  register: (data) => axiosInstance.post('/auth/register', data),

  forgotPassword: (data) => axiosInstance.post('/auth/forgot-password', data),

  resetPassword: (data) => axiosInstance.post('/auth/reset-password', data),

  logout: () => axiosInstance.post('/auth/logout'),

  // Admin: update a worker's account status (ACTIVE / INACTIVE / LOCKED)
  updateWorkerStatus: (id, data) => axiosInstance.patch(`/auth/${id}/status`, data),

  // Admin: lookup user by email
  getUserByEmail: (email) => axiosInstance.get(`/auth/email/${email}`),

  // Admin: get all case workers
  getAllCaseWorkers: () => axiosInstance.get('/auth/case-workers'),

  me: () => axiosInstance.get('/auth/me'),
};

// ===================== CITIZEN SERVICE =====================

export const citizenAPI = {
  // Public self-registration (creates full profile + auth account together)
  selfRegister: (data) => axiosInstance.post('/citizens/register', data),

  // Case Worker / Admin: register a citizen offline (on behalf of someone)
  registerByCaseWorker: (data) => axiosInstance.post('/citizens', data),

  // Get all citizens (Admin, Case Worker)
  getAllCitizens: () => axiosInstance.get('/citizens'),

  // Get citizen by internal DB id (Admin, Case Worker)
  getCitizenById: (id) => axiosInstance.get(`/citizens/${id}`),

  // Get logged-in citizen's own profile
  getMyProfile: () => axiosInstance.get('/citizens/me'),

  // Get citizen by auth userId (Admin, Case Worker, Citizen)
  getCitizenByUserId: (userId) => axiosInstance.get(`/citizens/user/${userId}`),

  // Get citizen by citizen number (Admin, Case Worker)
  getCitizenByNumber: (citizenNumber) => axiosInstance.get(`/citizens/number/${citizenNumber}`),
};

// ===================== PLAN SERVICE =====================

export const planAPI = {
  getAllPlans: () => axiosInstance.get('/plans'),
  getActivePlans: () => axiosInstance.get('/plans/active'),
  getPlanById: (id) => axiosInstance.get(`/plans/${id}`),
  createPlan: (data) => axiosInstance.post('/plans', data),
  updatePlan: (id, data) => axiosInstance.put(`/plans/${id}`, data),
  activatePlan: (id) => axiosInstance.patch(`/plans/${id}/activate`),
  deactivatePlan: (id) => axiosInstance.patch(`/plans/${id}/deactivate`),
  deletePlan: (id) => axiosInstance.delete(`/plans/${id}`),
};

// ===================== APPLICATION SERVICE =====================

export const applicationAPI = {
  // Application core
  createCitizenApplication: (data) => axiosInstance.post('/applications', data), // { planId }
  createManualApplication: (data) => axiosInstance.post('/applications/manual', data), // { citizenId, planId }
  getMyApplications: () => axiosInstance.get('/applications/my'),
  getApplication: (applicationNumber) => axiosInstance.get(`/applications/${applicationNumber}`),
  updateApplication: (applicationNumber, data) => axiosInstance.put(`/applications/${applicationNumber}`, data),
  submitApplication: (applicationNumber) => axiosInstance.post(`/applications/${applicationNumber}/submit`),
  getApplicationSummary: (applicationNumber) => axiosInstance.get(`/applications/${applicationNumber}/summary`),
  deleteApplication: (applicationNumber) => axiosInstance.delete(`/applications/${applicationNumber}`),

  // Admin / Case Worker
  getAllApplications: (page = 0, size = 10) => axiosInstance.get(`/applications?page=${page}&size=${size}`),
  getApplicationsByStatus: (status, page = 0, size = 10) => axiosInstance.get(`/applications/status/${status}?page=${page}&size=${size}`),
  getApplicationsByCitizen: (citizenId) => axiosInstance.get(`/applications/citizen/${citizenId}`),

  // Income details
  addIncomeDetails: (applicationNumber, data) => axiosInstance.post(`/applications/${applicationNumber}/income`, data),
  getIncomeDetails: (applicationNumber) => axiosInstance.get(`/applications/${applicationNumber}/income`),
  updateIncomeDetails: (applicationNumber, data) => axiosInstance.put(`/applications/${applicationNumber}/income`, data),

  // Education details
  addEducationDetails: (applicationNumber, data) => axiosInstance.post(`/applications/${applicationNumber}/education`, data),
  getEducationDetails: (applicationNumber) => axiosInstance.get(`/applications/${applicationNumber}/education`),
  updateEducationDetails: (applicationNumber, data) => axiosInstance.put(`/applications/${applicationNumber}/education`, data),

  // Family details
  addFamilyDetails: (applicationNumber, data) => axiosInstance.post(`/applications/${applicationNumber}/family`, data),
  getFamilyDetails: (applicationNumber) => axiosInstance.get(`/applications/${applicationNumber}/family`),
  updateFamilyDetails: (applicationNumber, data) => axiosInstance.put(`/applications/${applicationNumber}/family`, data),

  // Kids
  addKid: (applicationNumber, data) => axiosInstance.post(`/applications/${applicationNumber}/kids`, data),
  getKids: (applicationNumber) => axiosInstance.get(`/applications/${applicationNumber}/kids`),
  updateKid: (applicationNumber, kidId, data) => axiosInstance.put(`/applications/${applicationNumber}/kids/${kidId}`, data),
  deleteKid: (applicationNumber, kidId) => axiosInstance.delete(`/applications/${applicationNumber}/kids/${kidId}`),

  // Bank details
  addBankDetails: (applicationNumber, data) => axiosInstance.post(`/applications/${applicationNumber}/bank`, data),
  getBankDetails: (applicationNumber) => axiosInstance.get(`/applications/${applicationNumber}/bank`),
  updateBankDetails: (applicationNumber, data) => axiosInstance.put(`/applications/${applicationNumber}/bank`, data),
};

// ===================== ELIGIBILITY SERVICE =====================

export const eligibilityAPI = {
  evaluate: (applicationNumber) => axiosInstance.post('/eligibility/evaluate', { applicationNumber }),
  getByApplicationNumber: (applicationNumber) => axiosInstance.get(`/eligibility/application/${applicationNumber}`),
  getByApplicationId: (applicationId) => axiosInstance.get(`/eligibility/${applicationId}`),
};

// ===================== PAYMENT SERVICE =====================

export const paymentAPI = {
  // Fetch/refresh a valid payment token for an application (safe to call anytime pre-payment)
  regeneratePaymentLink: (applicationNumber) => axiosInstance.post(`/payments/${applicationNumber}/regenerate`),

  // Complete payment using a valid token
  completePayment: (paymentToken, data) => axiosInstance.post(`/payments/${paymentToken}/complete`, data),

  // Admin only
  getPayment: (paymentToken) => axiosInstance.get(`/payments/${paymentToken}`),

  // Admin, Case Worker, Citizen (own applications only)
  getPaymentByApplicationNumber: (applicationNumber) => axiosInstance.get(`/payments/application/${applicationNumber}`),

  // Get all payments (Admin / Dashboard count)
  getAllPayments: () => axiosInstance.get('/payments'),
};

// ===================== BENEFIT SERVICE =====================

export const benefitAPI = {
  // Admin only — disburses benefit for an APPROVED application
  disburseBenefit: (applicationNumber) => axiosInstance.post('/benefits/disburse', { applicationNumber }),

  // Admin only — bulk disburse all benefits due
  disburseDueBenefits: () => axiosInstance.post('/benefits/disburse-due'),

  // Admin only — retrieves all benefit transactions
  getAllBenefits: () => axiosInstance.get('/benefits'),
};

// ===================== REPORT SERVICE =====================

export const reportAPI = {
  generateReport: (filter) => axiosInstance.post('/reports/generate', filter),
  getAllPlans: () => axiosInstance.get('/reports/plans'),
};