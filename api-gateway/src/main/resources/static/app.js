const $ = id => document.getElementById(id);
const notice = $('notice');
const registration = $('registrations-form');
const levels = ['', 'Débutant', 'Intermédiaire', 'Avancé'];
const state = { skiers: [], courses: [] };

async function api(path, method = 'GET', data) {
  const options = data === undefined ? { method } : {
    method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data)
  };
  const response = await fetch(`/api/${path}`, options);
  const body = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) throw new Error(body?.detail || `Erreur HTTP ${response.status}`);
  return body;
}

function message(text, error = false) {
  notice.className = error ? 'error' : 'ok';
  notice.textContent = text;
}

function listItem(text) {
  const li = document.createElement('li');
  const span = document.createElement('span');
  span.textContent = text;
  li.append(span);
  return li;
}

function action(text, handler) {
  const button = document.createElement('button');
  button.className = 'secondary';
  button.textContent = text;
  button.addEventListener('click', handler);
  return button;
}

const describeSkier = skier => `${skier.firstName} ${skier.lastName} · ${skier.city}`;
const describeCourse = course => `${course.name} · ${levels[course.level]}`;

function setOptions(select, rows, description, placeholder) {
  const selected = select.value;
  select.replaceChildren(new Option(placeholder, ''), ...rows.map(row => new Option(description(row), row.id)));
  select.value = [...select.options].some(option => option.value === selected) ? selected : '';
}

function setupCatalog(path, fields, describe, filter) {
  const form = $(`${path}-form`);
  const list = $(`${path}-list`);
  let editing = null;

  function render() {
    const items = state[path].filter(filter).map(row => {
      const li = listItem(`#${row.id} · ${describe(row)}`);
      li.append(action('Modifier', () => {
        editing = row.id;
        for (const field of fields) form.elements[field].value = row[field];
        form.querySelector('button').textContent = 'Enregistrer';
        form.querySelector('[type=reset]').hidden = false;
        form.elements[fields[0]].focus();
      }), action('Supprimer', async () => {
        if (!confirm(`Supprimer ${describe(row)} ?`)) return;
        try {
          await api(`${path}/${row.id}`, 'DELETE');
          if (editing === row.id) form.reset();
          await load();
          message('Supprimé.');
        } catch (error) { message(error.message, true); }
      }));
      return li;
    });
    list.replaceChildren(...(items.length ? items : [listItem('Aucun résultat.')]));
  }

  async function load() {
    state[path] = await api(path);
    render();
    const isSkier = path === 'skiers';
    setOptions(registration.elements[isSkier ? 'skierId' : 'courseId'], state[path], describe,
      isSkier ? 'Choisir un skieur' : 'Choisir un cours');
    if (!isSkier && state.courses.length && !state.courses.some(row => row.id === Number($('course-id').value))) {
      $('course-id').value = state.courses[0].id;
    }
  }

  form.addEventListener('reset', () => {
    editing = null;
    form.querySelector('button').textContent = 'Ajouter';
    form.querySelector('[type=reset]').hidden = true;
  });
  form.addEventListener('submit', async event => {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(form));
    if ('level' in data) data.level = Number(data.level);
    form.querySelector('button').disabled = true;
    try {
      await api(editing ? `${path}/${editing}` : path, editing ? 'PUT' : 'POST', data);
      form.reset();
      await load();
      message('Enregistré.');
    } catch (error) { message(error.message, true); }
    finally { form.querySelector('button').disabled = false; }
  });
  return { load, render };
}

const skiers = setupCatalog('skiers', ['firstName', 'lastName', 'city'], describeSkier,
  row => describeSkier(row).toLowerCase().includes($('skiers-search').value.trim().toLowerCase()));
const courses = setupCatalog('courses', ['name', 'level'], describeCourse,
  row => !$('courses-filter').value || row.level === Number($('courses-filter').value));
$('skiers-search').addEventListener('input', skiers.render);
$('courses-filter').addEventListener('change', courses.render);

async function loadRegistrations() {
  const rows = await api('registrations');
  $('registrations-list').replaceChildren(...(rows.length
    ? rows.map(row => listItem(`${row.skierName} → ${row.courseName}`))
    : [listItem('Aucune inscription.')]));
  return rows;
}

registration.addEventListener('submit', async event => {
  event.preventDefault();
  const body = Object.fromEntries([...new FormData(registration)].map(([key, value]) => [key, Number(value)]));
  registration.querySelector('button').disabled = true;
  try {
    const { id } = await api('registrations', 'POST', body);
    message('Commande acceptée.');
    for (let i = 0; i < 5; i++) {
      if ((await loadRegistrations()).some(row => row.id === id)) {
        message('Inscription confirmée.');
        break;
      }
      await new Promise(resolve => setTimeout(resolve, 500));
    }
  } catch (error) { message(error.message, true); }
  finally { registration.querySelector('button').disabled = false; }
});

$('refresh').addEventListener('click', refresh);
function refresh() {
  notice.textContent = '';
  for (const load of [skiers.load, courses.load, loadRegistrations]) {
    load().catch(error => message(error.message, true));
  }
}

document.querySelectorAll('[data-page]').forEach(button => button.addEventListener('click', () => {
  document.querySelectorAll('[data-page]').forEach(tab => {
    const active = tab === button;
    tab.setAttribute('aria-pressed', active);
    $(tab.dataset.page).hidden = !active;
  });
}));

refresh();
