import { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { applicationAPI } from '../../api/endpoints';
import { useAuth } from '../../context/AuthContext';
import DocumentUploadStep from '../../components/DocumentUploadStep';
import './ApplicationWizard.css';

const STEPS = ['Income', 'Education', 'Family', 'Kids', 'Bank', 'Documents', 'Review'];

const initialIncome = { employmentStatus: '', monthlySalaryIncome: '', monthlyBusinessIncome: '', monthlyPropertyIncome: '', monthlyOtherIncome: '' };
const initialEducation = { highestQualification: '', universityName: '', passingYear: '', percentage: '' };
const initialFamily = { maritalStatus: '', spouseName: '', numberOfChildren: '', familyMembers: '' };
const initialKid = { childName: '', gender: '', dateOfBirth: '', aadhaarNumber: '' };
const initialBank = { accountHolderName: '', bankName: '', accountNumber: '', ifscCode: '', branchName: '' };

export default function ApplicationWizard() {
  const { applicationNumber } = useParams();
  const navigate = useNavigate();
  const { role } = useAuth();

  const [stepIndex, setStepIndex] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const [application, setApplication] = useState(null);
  const [income, setIncome] = useState(initialIncome);
  const [incomeExists, setIncomeExists] = useState(false);
  const [education, setEducation] = useState(initialEducation);
  const [educationExists, setEducationExists] = useState(false);
  const [family, setFamily] = useState(initialFamily);
  const [familyExists, setFamilyExists] = useState(false);
  const [kids, setKids] = useState([]);
  const [bank, setBank] = useState(initialBank);
  const [bankExists, setBankExists] = useState(false);

  const needsKids = Number(family.numberOfChildren) > 0;

  // Derive kidForms directly during render instead of storing it in state
  const count = Number(family.numberOfChildren) || 0;
  const kidForms = [];
  for (let i = 0; i < count; i++) {
    if (kids[i]) {
      kidForms.push({ kidId: kids[i].id, ...kids[i] });
    } else {
      kidForms.push({ kidId: null, ...initialKid });
    }
  }

  const prefillFromPreviousApplication = useCallback(async () => {
    if (role !== 'CITIZEN') return;

    try {
      const listRes = await applicationAPI.getMyApplications();
      const others = listRes.data
        .filter((a) => a.applicationNumber !== applicationNumber)
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));

      for (const other of others) {
        try {
          const summaryRes = await applicationAPI.getApplicationSummary(other.applicationNumber);
          const prev = summaryRes.data;

          if (prev.income || prev.education || prev.family || prev.bank) {
            if (prev.income) setIncome({ ...initialIncome, ...prev.income });
            if (prev.education) setEducation({ ...initialEducation, ...prev.education });
            if (prev.family) setFamily({ ...initialFamily, ...prev.family });
            if (prev.bank) setBank({ ...initialBank, ...prev.bank });
            break;
          }
        } catch {
          // try the next one
        }
      }
    } catch {
      // couldn't fetch application history
    }
  }, [applicationNumber, role]);

  useEffect(() => {
    const loadSummary = async () => {
      setLoading(true);
      setStepIndex(0);
      setError('');

      setIncome(initialIncome);
      setIncomeExists(false);
      setEducation(initialEducation);
      setEducationExists(false);
      setFamily(initialFamily);
      setFamilyExists(false);
      setKids([]);
      setBank(initialBank);
      setBankExists(false);

      try {
        const res = await applicationAPI.getApplicationSummary(applicationNumber);
        const data = res.data;
        setApplication(data.application);

        if (data.income) { setIncome(data.income); setIncomeExists(true); }
        if (data.education) { setEducation(data.education); setEducationExists(true); }
        if (data.family) { setFamily(data.family); setFamilyExists(true); }
        if (data.kids) setKids(data.kids);
        if (data.bank) { setBank(data.bank); setBankExists(true); }

        const isBlankSoFar = !data.income && !data.education && !data.family && !data.bank;
        if (isBlankSoFar) {
          await prefillFromPreviousApplication();
        }
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to load application.');
      } finally {
        setLoading(false);
      }
    };
    loadSummary();
  }, [applicationNumber, prefillFromPreviousApplication]);

  const isSubmitted = application && application.status !== 'DRAFT';

  // ---------- Income ----------
  const saveIncome = async () => {
    setSaving(true);
    setError('');
    try {
      const payload = {
        employmentStatus: income.employmentStatus,
        monthlySalaryIncome: Number(income.monthlySalaryIncome || 0),
        monthlyBusinessIncome: Number(income.monthlyBusinessIncome || 0),
        monthlyPropertyIncome: Number(income.monthlyPropertyIncome || 0),
        monthlyOtherIncome: Number(income.monthlyOtherIncome || 0),
      };
      const res = incomeExists
        ? await applicationAPI.updateIncomeDetails(applicationNumber, payload)
        : await applicationAPI.addIncomeDetails(applicationNumber, payload);
      setIncome(res.data);
      setIncomeExists(true);
      setStepIndex((i) => i + 1);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save income details.');
    } finally {
      setSaving(false);
    }
  };

  // ---------- Education ----------
  const saveEducation = async () => {
    setSaving(true);
    setError('');
    try {
      const payload = {
        highestQualification: education.highestQualification,
        universityName: education.universityName,
        passingYear: Number(education.passingYear),
        percentage: Number(education.percentage),
      };
      const res = educationExists
        ? await applicationAPI.updateEducationDetails(applicationNumber, payload)
        : await applicationAPI.addEducationDetails(applicationNumber, payload);
      setEducation(res.data);
      setEducationExists(true);
      setStepIndex((i) => i + 1);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save education details.');
    } finally {
      setSaving(false);
    }
  };

  // ---------- Family ----------
  const saveFamily = async () => {
    setSaving(true);
    setError('');
    try {
      const payload = {
        maritalStatus: family.maritalStatus,
        spouseName: family.spouseName || null,
        numberOfChildren: Number(family.numberOfChildren || 0),
        familyMembers: Number(family.familyMembers),
      };
      const res = familyExists
        ? await applicationAPI.updateFamilyDetails(applicationNumber, payload)
        : await applicationAPI.addFamilyDetails(applicationNumber, payload);
      setFamily(res.data);
      setFamilyExists(true);

      const hasChildren = Number(res.data.numberOfChildren) > 0;
      setStepIndex((i) => (hasChildren ? i + 1 : i + 2));
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save family details.');
    } finally {
      setSaving(false);
    }
  };

  // ---------- Kids ----------
  const updateKidForm = (index, field, value) => {
    // Instead of local kidForms state, we update the underlying `kids` state array or mutate temporary inputs.
    // For simplicity with derived kidForms, we can maintain temporary input state or update `kids` directly:
    setKids((prevKids) => {
      const next = [...prevKids];
      // Ensure object exists at index
      next[index] = { ...(next[index] || initialKid), [field]: value };
      return next;
    });
  };

  const saveAllKids = async () => {
    for (const form of kidForms) {
      if (!form.childName || !form.gender || !form.dateOfBirth || !form.aadhaarNumber) {
        setError('Please fill in all fields for every child before continuing.');
        return;
      }
    }

    setSaving(true);
    setError('');
    try {
      const savedKids = [];
      for (const form of kidForms) {
        const payload = {
          childName: form.childName,
          gender: form.gender,
          dateOfBirth: form.dateOfBirth,
          aadhaarNumber: form.aadhaarNumber,
        };
        if (form.kidId) {
          const res = await applicationAPI.updateKid(applicationNumber, form.kidId, payload);
          savedKids.push(res.data);
        } else {
          const res = await applicationAPI.addKid(applicationNumber, payload);
          savedKids.push(res.data);
        }
      }
      setKids(savedKids);
      setStepIndex((i) => i + 1);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save children details.');
    } finally {
      setSaving(false);
    }
  };

  // ---------- Bank ----------
  const saveBank = async () => {
    setSaving(true);
    setError('');
    try {
      const res = bankExists
        ? await applicationAPI.updateBankDetails(applicationNumber, bank)
        : await applicationAPI.addBankDetails(applicationNumber, bank);
      setBank(res.data);
      setBankExists(true);
      setStepIndex((i) => i + 1);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save bank details.');
    } finally {
      setSaving(false);
    }
  };

  // ---------- Submit ----------
  const handleFinalSubmit = async () => {
    setSaving(true);
    setError('');
    try {
      await applicationAPI.submitApplication(applicationNumber);
      navigate(role === 'CITIZEN' ? '/citizen/applications' : '/caseworker/applications');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit application.');
    } finally {
      setSaving(false);
    }
  };

  const goToStep = (index) => {
    if (STEPS[index] === 'Kids' && !needsKids) {
      setStepIndex(index + (index > stepIndex ? 1 : -1));
      return;
    }
    setStepIndex(index);
  };

  if (loading) return <div className="aw-page"><p className="aw-loading">Loading application...</p></div>;

  return (
    <div className="aw-page">
      <div className="aw-header">
        <h1>Application {applicationNumber}</h1>
        <p>{application?.plan?.planName} — Complete all sections and submit.</p>
      </div>

      {isSubmitted && (
        <div className="aw-notice">
          This application has already been submitted (status: {application.status}) and can no longer be edited.
        </div>
      )}

      <div className="aw-steps-bar">
        {STEPS.map((step, idx) => {
          if (step === 'Kids' && !needsKids) return null;
          return (
            <div
              key={step}
              className={idx === stepIndex ? 'aw-step aw-step-active' : idx < stepIndex ? 'aw-step aw-step-done' : 'aw-step'}
              onClick={() => !isSubmitted && goToStep(idx)}
            >
              {step}
            </div>
          );
        })}
      </div>

      {error && <div className="aw-error">{error}</div>}

      <div className="aw-card">
        {/* ---------------- INCOME ---------------- */}
        {STEPS[stepIndex] === 'Income' && (
          <div className="aw-form">
            <div className="form-group">
              <label>Employment Status</label>
              <select value={income.employmentStatus} onChange={(e) => setIncome({ ...income, employmentStatus: e.target.value })} disabled={isSubmitted}>
                <option value="">Select status</option>
                <option value="EMPLOYED">Employed</option>
                <option value="UNEMPLOYED">Unemployed</option>
                <option value="SELF_EMPLOYED">Self-Employed</option>
              </select>
            </div>
            <div className="aw-grid">
              <div className="form-group">
                <label>Monthly Salary Income (₹)</label>
                <input type="number" value={income.monthlySalaryIncome} onChange={(e) => setIncome({ ...income, monthlySalaryIncome: e.target.value })} disabled={isSubmitted} />
              </div>
              <div className="form-group">
                <label>Monthly Business Income (₹)</label>
                <input type="number" value={income.monthlyBusinessIncome} onChange={(e) => setIncome({ ...income, monthlyBusinessIncome: e.target.value })} disabled={isSubmitted} />
              </div>
              <div className="form-group">
                <label>Monthly Property Income (₹)</label>
                <input type="number" value={income.monthlyPropertyIncome} onChange={(e) => setIncome({ ...income, monthlyPropertyIncome: e.target.value })} disabled={isSubmitted} />
              </div>
              <div className="form-group">
                <label>Other Monthly Income (₹)</label>
                <input type="number" value={income.monthlyOtherIncome} onChange={(e) => setIncome({ ...income, monthlyOtherIncome: e.target.value })} disabled={isSubmitted} />
              </div>
            </div>
            {!isSubmitted && (
              <button className="aw-next-btn" onClick={saveIncome} disabled={saving || !income.employmentStatus}>
                {saving ? 'Saving...' : 'Save & Continue'}
              </button>
            )}
          </div>
        )}

        {/* ---------------- EDUCATION ---------------- */}
        {STEPS[stepIndex] === 'Education' && (
          <div className="aw-form">
            <div className="form-group">
              <label>Highest Qualification</label>
              <select value={education.highestQualification} onChange={(e) => setEducation({ ...education, highestQualification: e.target.value })} disabled={isSubmitted}>
                <option value="">Select qualification</option>
                <option value="NO_FORMAL_EDUCATION">No Formal Education</option>
                <option value="PRIMARY">Primary</option>
                <option value="SSC">SSC</option>
                <option value="HSC">HSC</option>
                <option value="DIPLOMA">Diploma</option>
                <option value="GRADUATE">Graduate</option>
                <option value="POST_GRADUATE">Post Graduate</option>
                <option value="DOCTORATE">Doctorate</option>
              </select>
            </div>
            <div className="aw-grid">
              <div className="form-group">
                <label>University / Institution Name</label>
                <input type="text" value={education.universityName} onChange={(e) => setEducation({ ...education, universityName: e.target.value })} disabled={isSubmitted} />
              </div>
              <div className="form-group">
                <label>Passing Year</label>
                <input type="number" value={education.passingYear} onChange={(e) => setEducation({ ...education, passingYear: e.target.value })} disabled={isSubmitted} />
              </div>
              <div className="form-group">
                <label>Percentage (%)</label>
                <input type="number" step="0.01" min="0" max="100" value={education.percentage} onChange={(e) => setEducation({ ...education, percentage: e.target.value })} disabled={isSubmitted} />
              </div>
            </div>
            {!isSubmitted && (
              <button className="aw-next-btn" onClick={saveEducation} disabled={saving || !education.highestQualification || !education.universityName}>
                {saving ? 'Saving...' : 'Save & Continue'}
              </button>
            )}
          </div>
        )}

        {/* ---------------- FAMILY ---------------- */}
        {STEPS[stepIndex] === 'Family' && (
          <div className="aw-form">
            <div className="form-group">
              <label>Marital Status</label>
              <select value={family.maritalStatus} onChange={(e) => setFamily({ ...family, maritalStatus: e.target.value })} disabled={isSubmitted}>
                <option value="">Select status</option>
                <option value="SINGLE">Single</option>
                <option value="MARRIED">Married</option>
                <option value="DIVORCED">Divorced</option>
                <option value="WIDOWED">Widowed</option>
              </select>
            </div>
            {family.maritalStatus === 'MARRIED' && (
              <div className="form-group">
                <label>Spouse Name</label>
                <input type="text" value={family.spouseName || ''} onChange={(e) => setFamily({ ...family, spouseName: e.target.value })} disabled={isSubmitted} />
              </div>
            )}
            <div className="aw-grid">
              <div className="form-group">
                <label>Number of Children</label>
                <input type="number" min="0" value={family.numberOfChildren} onChange={(e) => setFamily({ ...family, numberOfChildren: e.target.value })} disabled={isSubmitted} />
              </div>
              <div className="form-group">
                <label>Total Family Members</label>
                <input type="number" min="1" value={family.familyMembers} onChange={(e) => setFamily({ ...family, familyMembers: e.target.value })} disabled={isSubmitted} />
              </div>
            </div>
            {!isSubmitted && (
              <button className="aw-next-btn" onClick={saveFamily} disabled={saving || !family.maritalStatus || !family.familyMembers}>
                {saving ? 'Saving...' : 'Save & Continue'}
              </button>
            )}
          </div>
        )}

        {/* ---------------- KIDS ---------------- */}
        {STEPS[stepIndex] === 'Kids' && needsKids && (
          <div className="aw-form">
            <p className="aw-hint">You indicated {family.numberOfChildren} child(ren). Fill in each child's details below.</p>

            {kidForms.map((form, index) => (
              <div className="aw-kid-form-block" key={index}>
                <div className="aw-kid-form-title">Child {index + 1}</div>
                <div className="aw-grid">
                  <div className="form-group">
                    <label>Child Name</label>
                    <input
                      type="text"
                      value={form.childName}
                      onChange={(e) => updateKidForm(index, 'childName', e.target.value)}
                      disabled={isSubmitted}
                    />
                  </div>
                  <div className="form-group">
                    <label>Gender</label>
                    <select
                      value={form.gender}
                      onChange={(e) => updateKidForm(index, 'gender', e.target.value)}
                      disabled={isSubmitted}
                    >
                      <option value="">Select gender</option>
                      <option value="MALE">Male</option>
                      <option value="FEMALE">Female</option>
                      <option value="OTHER">Other</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label>Date of Birth</label>
                    <input
                      type="date"
                      value={form.dateOfBirth}
                      onChange={(e) => updateKidForm(index, 'dateOfBirth', e.target.value)}
                      disabled={isSubmitted}
                    />
                  </div>
                  <div className="form-group">
                    <label>Aadhaar Number</label>
                    <input
                      type="text"
                      value={form.aadhaarNumber}
                      onChange={(e) => updateKidForm(index, 'aadhaarNumber', e.target.value)}
                      disabled={isSubmitted}
                    />
                  </div>
                </div>
              </div>
            ))}

            {!isSubmitted && (
              <button className="aw-next-btn" onClick={saveAllKids} disabled={saving}>
                {saving ? 'Saving...' : 'Save & Continue'}
              </button>
            )}
          </div>
        )}

        {/* ---------------- BANK ---------------- */}
        {STEPS[stepIndex] === 'Bank' && (
          <div className="aw-form">
            <div className="aw-grid">
              <div className="form-group">
                <label>Account Holder Name</label>
                <input type="text" value={bank.accountHolderName} onChange={(e) => setBank({ ...bank, accountHolderName: e.target.value })} disabled={isSubmitted} />
              </div>
              <div className="form-group">
                <label>Bank Name</label>
                <input type="text" value={bank.bankName} onChange={(e) => setBank({ ...bank, bankName: e.target.value })} disabled={isSubmitted} />
              </div>
              <div className="form-group">
                <label>Account Number</label>
                <input type="text" value={bank.accountNumber} onChange={(e) => setBank({ ...bank, accountNumber: e.target.value })} disabled={isSubmitted} />
              </div>
              <div className="form-group">
                <label>IFSC Code</label>
                <input type="text" value={bank.ifscCode} onChange={(e) => setBank({ ...bank, ifscCode: e.target.value.toUpperCase() })} disabled={isSubmitted} />
              </div>
              <div className="form-group aw-grid-full">
                <label>Branch Name</label>
                <input type="text" value={bank.branchName} onChange={(e) => setBank({ ...bank, branchName: e.target.value })} disabled={isSubmitted} />
              </div>
            </div>
            {!isSubmitted && (
              <button
                className="aw-next-btn"
                onClick={saveBank}
                disabled={saving || !bank.accountHolderName || !bank.bankName || !bank.accountNumber || !bank.ifscCode}
              >
                {saving ? 'Saving...' : 'Save & Continue'}
              </button>
            )}
          </div>
        )}

        {/* ---------------- DOCUMENTS ---------------- */}
        {STEPS[stepIndex] === 'Documents' && (
          <DocumentUploadStep
            applicationNumber={applicationNumber}
            disabled={isSubmitted}
            onContinue={() => setStepIndex(stepIndex + 1)}
          />
        )}

        {/* ---------------- REVIEW ---------------- */}
        {STEPS[stepIndex] === 'Review' && (
          <div className="aw-form">
            <h3 className="aw-review-title">Review Your Application</h3>

            <div className="aw-review-section">
              <span className="aw-review-label">Plan</span>
              <span>{application?.plan?.planName}</span>
            </div>
            <div className="aw-review-section">
              <span className="aw-review-label">Employment</span>
              <span>{income.employmentStatus}</span>
            </div>
            <div className="aw-review-section">
              <span className="aw-review-label">Highest Qualification</span>
              <span>{education.highestQualification}</span>
            </div>
            <div className="aw-review-section">
              <span className="aw-review-label">Marital Status</span>
              <span>{family.maritalStatus}</span>
            </div>
            {needsKids && (
              <div className="aw-review-section">
                <span className="aw-review-label">Children</span>
                <span>{kids.length} added</span>
              </div>
            )}
            <div className="aw-review-section">
              <span className="aw-review-label">Bank Account</span>
              <span>{bank.bankName} — {bank.accountNumber}</span>
            </div>

            {!isSubmitted ? (
              <>
                <p className="aw-hint">Once submitted, this application cannot be edited. Please review carefully.</p>
                <button className="aw-submit-btn" onClick={handleFinalSubmit} disabled={saving}>
                  {saving ? 'Submitting...' : 'Submit Application'}
                </button>
              </>
            ) : (
              <p className="aw-notice">This application has been submitted and is now {application.status}.</p>
            )}
          </div>
        )}
      </div>
    </div>
  );
}