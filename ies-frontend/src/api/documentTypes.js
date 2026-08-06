export const DOCUMENT_TYPES = [
  { key: 'aadhaar', label: 'Aadhaar Card', required: true, accept: '.pdf,.jpg,.jpeg,.png' },
  { key: 'income-proof', label: 'Income Certificate / Salary Slip', required: true, accept: '.pdf,.jpg,.jpeg,.png' },
  { key: 'address-proof', label: 'Address Proof', required: true, accept: '.pdf,.jpg,.jpeg,.png' },
  { key: 'bank-passbook', label: 'Bank Passbook / Cancelled Cheque', required: true, accept: '.pdf,.jpg,.jpeg,.png' },
  { key: 'photo', label: 'Passport Size Photo', required: false, accept: '.jpg,.jpeg,.png' },
];

export const REQUIRED_DOCUMENT_KEYS = DOCUMENT_TYPES.filter((d) => d.required).map((d) => d.key);