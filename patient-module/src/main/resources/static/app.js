const API = '/api';
let patients = [];
let currentId = null;
let editingId = null;

const $ = (id) => document.getElementById(id);

async function api(path, opts = {}) {
  const res = await fetch(API + path, {
    headers: { 'Content-Type': 'application/json' },
    ...opts,
  });
  if (!res.ok) throw new Error(`${res.status} ${await res.text()}`);
  if (res.status === 204) return null;
  return res.json();
}

async function loadPatients() {
  patients = await api('/patients');
  renderPatients();
}

function renderPatients() {
  const q = $('search').value.toLowerCase();
  const list = $('patientList');
  list.innerHTML = '';
  patients
    .filter(p => !q || (p.fullName || '').toLowerCase().includes(q))
    .forEach(p => {
      const li = document.createElement('li');
      li.textContent = p.fullName;
      if (p.id === currentId) li.classList.add('active');
      li.onclick = () => selectPatient(p.id);
      list.appendChild(li);
    });
}

async function selectPatient(id) {
  currentId = id;
  renderPatients();
  $('emptyState').classList.add('hidden');
  $('patientView').classList.remove('hidden');
  const p = await api('/patients/' + id);
  $('pName').textContent = p.fullName;
  $('pDob').textContent = p.dob || '—';
  $('pGender').textContent = p.gender || '—';
  $('pPhone').textContent = p.phone || '—';
  $('pEmail').textContent = p.email || '—';
  $('pAddress').textContent = p.address || '—';
  $('pAllergies').textContent = p.allergies || 'None recorded';
  await Promise.all([loadAnalyses(), loadHistory()]);
}

async function loadAnalyses() {
  const items = await api(`/patients/${currentId}/analyses`);
  const ul = $('analysisList');
  ul.innerHTML = '';
  if (items.length === 0) { ul.innerHTML = '<li style="color:var(--muted)">No analyses yet.</li>'; return; }
  items.forEach(a => {
    const pct = Math.round(a.confidenceScore * 100);
    const status = (a.reviewStatus || 'PENDING').toLowerCase();
    const li = document.createElement('li');
    li.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center">
        <strong>${a.predictedConditions}</strong>
        <span class="badge ${status}">${a.reviewStatus}</span>
      </div>
      <div class="confidence-bar"><div style="width:${pct}%"></div></div>
      <div style="color:var(--muted);font-size:12px">Confidence: ${pct}% · ${new Date(a.analyzedAt).toLocaleString()}</div>
      ${a.doctorNotes ? `<div style="margin-top:6px;font-size:13px">📝 ${a.doctorNotes}</div>` : ''}
      ${status === 'pending' ? `
        <div style="margin-top:8px;display:flex;gap:6px">
          <button class="btn btn-primary" data-act="approve" data-id="${a.id}">Approve</button>
          <button class="btn" data-act="reject" data-id="${a.id}">Reject</button>
        </div>` : ''}
    `;
    ul.appendChild(li);
  });
  ul.querySelectorAll('button[data-act]').forEach(b => {
    b.onclick = async () => {
      const notes = prompt('Doctor notes (optional):') || '';
      await api(`/analyses/${b.dataset.id}/review`, {
        method: 'POST',
        body: JSON.stringify({ status: b.dataset.act === 'approve' ? 'APPROVED' : 'REJECTED', notes }),
      });
      loadAnalyses();
    };
  });
}

async function loadHistory() {
  const items = await api(`/patients/${currentId}/history`);
  const ul = $('historyList');
  ul.innerHTML = '';
  if (items.length === 0) { ul.innerHTML = '<li style="color:var(--muted)">No external records synced yet.</li>'; return; }
  items.forEach(h => {
    const li = document.createElement('li');
    li.innerHTML = `
      <div style="display:flex;justify-content:space-between">
        <strong>${h.sourceSystem}</strong>
        <span style="color:var(--muted);font-size:12px">${new Date(h.syncedAt).toLocaleString()}</span>
      </div>
      <div style="font-size:13px;color:var(--muted)">Ref: ${h.externalRecordId}</div>
      <div style="margin-top:6px">${h.summary || ''}</div>
      <div style="margin-top:4px;font-size:13px"><b>Diagnoses:</b> ${h.diagnoses || '—'}</div>
      <div style="font-size:13px"><b>Medications:</b> ${h.medications || '—'}</div>
    `;
    ul.appendChild(li);
  });
}

// Modal
function openModal(patient = null) {
  editingId = patient ? patient.id : null;
  $('modalTitle').textContent = patient ? 'Edit Patient' : 'New Patient';
  const f = $('patientForm');
  f.reset();
  if (patient) {
    for (const k of ['fullName','dob','gender','address','allergies','phone','email']) {
      if (f[k]) f[k].value = patient[k] || '';
    }
  }
  $('modal').classList.remove('hidden');
}
function closeModal() { $('modal').classList.add('hidden'); }

// Events
$('newPatientBtn').onclick = () => openModal();
$('cancelBtn').onclick = closeModal;
$('search').oninput = renderPatients;

$('patientForm').onsubmit = async (e) => {
  e.preventDefault();
  const data = Object.fromEntries(new FormData(e.target));
  if (!data.dob) delete data.dob;
  if (editingId) {
    await api('/patients/' + editingId, { method: 'PUT', body: JSON.stringify(data) });
  } else {
    const p = await api('/patients', { method: 'POST', body: JSON.stringify(data) });
    currentId = p.id;
  }
  closeModal();
  await loadPatients();
  if (currentId) selectPatient(currentId);
};

$('editBtn').onclick = async () => {
  const p = await api('/patients/' + currentId);
  openModal(p);
};

$('analyzeBtn').onclick = async () => {
  const description = $('symptomText').value.trim();
  if (!description) return;
  await api(`/patients/${currentId}/symptoms`, {
    method: 'POST',
    body: JSON.stringify({ description }),
  });
  $('symptomText').value = '';
  loadAnalyses();
};

$('syncBtn').onclick = async () => {
  await api(`/patients/${currentId}/history/sync`, {
    method: 'POST',
    body: JSON.stringify({ sourceSystem: 'EXTERNAL_EHR' }),
  });
  loadHistory();
};

loadPatients();
