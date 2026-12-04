const resultList = document.getElementById('test-results');
const status = document.getElementById('test-status');
const buttons = [...document.querySelectorAll('[data-test]')];

async function probe(path) {
  const start = performance.now();
  const response = await fetch(`/api/demo/${path}`);
  const body = await response.json().catch(() => ({}));
  return { code: response.status, ms: Math.round(performance.now() - start), ...body };
}

function result(list, label, text, pass) {
  const row = document.createElement('li');
  const name = document.createElement('span');
  const value = document.createElement('strong');
  name.textContent = label;
  value.textContent = text;
  value.className = pass ? 'ok' : 'error';
  row.append(name, value);
  list.append(row);
}

function show(label, response, expected, timingOk = true) {
  const details = response.instance || response.detail || '';
  const pass = response.code === expected && timingOk;
  result(resultList, label, `${pass ? 'OK' : 'Échec'} · HTTP ${response.code} · ${response.ms} ms ${details}`, pass);
  return pass;
}

// TESTS VISUELS : les boutons font de vrais appels et affichent le statut et la durée.
for (const button of buttons) {
  button.addEventListener('click', async () => {
    const test = button.dataset.test;
    const id = document.getElementById('course-id');
    if (['check', 'balance', 'rate'].includes(test) && (!id.value || !id.reportValidity())) return;
    const course = `courses/${id.value}`;
    buttons.forEach(item => item.disabled = true);
    resultList.replaceChildren();
    status.textContent = 'Test en cours…';
    try {
      let passed;
      if (['balance', 'rate'].includes(test)) await new Promise(resolve => setTimeout(resolve, 1000));
      if (test === 'check') {
        passed = show('Lecture du cours', await probe(course), 200);
      } else if (test === 'balance') {
        const instances = new Set();
        const checks = [];
        for (let i = 1; i <= 4; i++) {
          const response = await probe(course);
          if (response.instance) instances.add(response.instance);
          checks.push(show(`Requête ${i}`, response, 200));
        }
        passed = checks.every(Boolean) && instances.size >= 2;
        result(resultList, 'Instances distinctes', String(instances.size), passed);
      } else if (test === 'rate') {
        const responses = await Promise.all(Array.from({ length: 16 }, () => probe(course)));
        const limited = responses.filter(response => response.code === 429).length;
        const accepted = responses.filter(response => response.code === 200).length;
        passed = limited > 0 && accepted > 0 && limited + accepted === responses.length;
        result(resultList, '16 requêtes simultanées', `${accepted} × 200 · ${limited} × 429`, passed);
      } else if (test === 'unavailable') {
        let response;
        for (let i = 1; i <= 4; i++) {
          response = await probe('fault/unavailable');
          show(`Requête ${i}`, response, 503);
          if (response.detail?.includes('OPEN')) break;
        }
        passed = response.code === 503 && response.detail?.includes('OPEN');
      } else {
        const response = await probe(`fault/${test}`);
        passed = show(button.textContent, response, 503, test !== 'slow' || response.ms >= 5000);
      }
      status.textContent = passed ? 'Test réussi.' : 'Vérifiez le résultat.';
      status.className = passed ? 'ok' : 'error';
    } catch (error) {
      status.textContent = error.message;
      status.className = 'error';
    } finally { buttons.forEach(item => item.disabled = false); }
  });
}

document.getElementById('report').addEventListener('change', async event => {
  const list = document.getElementById('outage-results');
  list.replaceChildren();
  if (!event.target.files.length) return;
  try {
    const rows = JSON.parse(await event.target.files[0].text());
    if (!Array.isArray(rows)) throw new Error();
    for (const row of rows) {
      result(list, `${row.test} · ${row.phase}`, `HTTP ${row.code} · ${row.ms} ms`, row.code === row.expected);
    }
  } catch { result(list, 'Rapport illisible.', '', false); }
});
