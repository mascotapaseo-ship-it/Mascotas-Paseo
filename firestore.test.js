const test = require('node:test');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');
const firebase = require('/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/compat/app').default;
require('/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/compat/firestore');

const PROJECT_ID = 'paseacosta-rules-test';
const rules = fs.readFileSync('firestore.rules', 'utf8');
const serverTimestamp = () => firebase.firestore.FieldValue.serverTimestamp();

let testEnv;

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: '127.0.0.1',
      port: 8085,
    },
  });
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

test.after(async () => {
  await testEnv.cleanup();
});

function ownerCtx(uid = 'owner_1') {
  return testEnv.authenticatedContext(uid);
}

function unauthCtx() {
  return testEnv.unauthenticatedContext();
}

function validWorkspace(userId = 'owner_1') {
  return {
    userId,
    theme: 'auto',
    plan: 'estandar',
    cycle: 1,
    startedAt: '2026-12-15',
    brandName: 'PaseaCosta',
    whatsapp: '573000000000',
    adminPin: '2398',
    seeded: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

function validPet(userId = 'owner_1') {
  return {
    userId,
    mine: true,
    name: 'Rocky',
    breed: 'Criollo',
    size: 'Mediano (10 a 25 kg)',
    age: '3',
    ownerName: 'Cliente',
    phone: '3001234567',
    email: 'rocky@example.com',
    city: 'Atlántico',
    zone: 'Barranquilla · Norte',
    address: 'Cra 54 # 72-20',
    notes: 'Amigable',
    photo: '',
    plan: 'estandar',
    cycle: 1,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

function validEmployee(userId = 'owner_1') {
  return {
    userId,
    name: 'Carlos Mejía',
    phone: '3001112233',
    photo: '',
    city: 'Atlántico',
    zones: ['Barranquilla · Norte', 'Barranquilla · Riomar'],
    status: 'active',
    rating: 4.9,
    walksDone: 156,
    notes: '',
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

function validWalk(userId = 'owner_1') {
  return {
    userId,
    petId: 'p_1',
    date: '2026-12-20',
    slot: 'm1',
    walkerId: 'e_1',
    status: 'scheduled',
    photos: [],
    notes: '',
    rating: 0,
    trackIdx: 0,
    distance: 0.0,
    startedAtMs: null,
    finishedAtMs: null,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
}

test('unauthenticated users cannot read or write any collection', async () => {
  const db = unauthCtx().firestore();
  await assertFails(db.doc('users/owner_1').get());
  await assertFails(db.doc('users/owner_1').set(validWorkspace('owner_1')));
  await assertFails(db.collection('users/owner_1/pets').get());
  await assertFails(db.doc('users/owner_1/pets/p_1').set(validPet('owner_1')));
});

test('owner can create, read, update workspace and cannot list /users or access another user', async () => {
  const db1 = ownerCtx('owner_1').firestore();
  const db2 = ownerCtx('owner_2').firestore();

  await assertSucceeds(db1.doc('users/owner_1').set(validWorkspace('owner_1')));
  await assertSucceeds(db1.doc('users/owner_1').get());
  await assertSucceeds(db1.doc('users/owner_1').update({
    theme: 'dark',
    plan: 'premium',
    cycle: 3,
    updatedAt: serverTimestamp(),
  }));

  // Invalid PIN (< 4 chars) fails
  await assertFails(db1.doc('users/owner_1').update({
    adminPin: '12',
    updatedAt: serverTimestamp(),
  }));

  // Listing /users is denied
  await assertFails(db1.collection('users').get());

  // Cross-user access fails
  await assertFails(db2.doc('users/owner_1').get());
  await assertFails(db2.doc('users/owner_1').update({ theme: 'light', updatedAt: serverTimestamp() }));
  await assertFails(db2.doc('users/owner_1').delete());
});

test('pets subcollection CRUD enforces owner, validation, and isolation', async () => {
  const db1 = ownerCtx('owner_1').firestore();
  const db2 = ownerCtx('owner_2').firestore();

  await assertSucceeds(db1.doc('users/owner_1/pets/p_1').set(validPet('owner_1')));
  await assertSucceeds(db1.collection('users/owner_1/pets').get());
  await assertSucceeds(db1.doc('users/owner_1/pets/p_1').update({
    name: 'Max',
    updatedAt: serverTimestamp(),
  }));

  // Changing userId fails
  await assertFails(db1.doc('users/owner_1/pets/p_1').update({
    userId: 'owner_2',
    updatedAt: serverTimestamp(),
  }));

  // Empty name fails
  await assertFails(db1.doc('users/owner_1/pets/p_bad').set({
    ...validPet('owner_1'),
    name: '',
  }));

  // Cross-user read/list/delete fails
  await assertFails(db2.collection('users/owner_1/pets').get());
  await assertFails(db2.doc('users/owner_1/pets/p_1').delete());

  await assertSucceeds(db1.doc('users/owner_1/pets/p_1').delete());
});

test('employees and walks subcollections enforce enums, ranges, and isolation', async () => {
  const db1 = ownerCtx('owner_1').firestore();
  const db2 = ownerCtx('owner_2').firestore();

  await assertSucceeds(db1.doc('users/owner_1/employees/e_1').set(validEmployee('owner_1')));
  await assertSucceeds(db1.doc('users/owner_1/employees/e_1').update({
    status: 'inactive',
    updatedAt: serverTimestamp(),
  }));

  // Invalid status fails
  await assertFails(db1.doc('users/owner_1/employees/e_1').update({
    status: 'fired',
    updatedAt: serverTimestamp(),
  }));

  await assertSucceeds(db1.doc('users/owner_1/walks/w_1').set(validWalk('owner_1')));
  await assertSucceeds(db1.doc('users/owner_1/walks/w_1').update({
    status: 'active',
    trackIdx: 12,
    distance: 0.72,
    updatedAt: serverTimestamp(),
  }));

  // Invalid rating (> 5) fails
  await assertFails(db1.doc('users/owner_1/walks/w_1').update({
    rating: 6,
    updatedAt: serverTimestamp(),
  }));

  // Invalid slot fails
  await assertFails(db1.doc('users/owner_1/walks/w_bad').set({
    ...validWalk('owner_1'),
    slot: 'n1',
  }));

  await assertFails(db2.collection('users/owner_1/walks').get());
});

test('notifications and chatMessages enforce owner and immutability rules', async () => {
  const db1 = ownerCtx('owner_1').firestore();
  const db2 = ownerCtx('owner_2').firestore();

  await assertSucceeds(db1.doc('users/owner_1/notifications/n_1').set({
    userId: 'owner_1',
    text: 'Paseo iniciado para Rocky',
    atMs: 1700000000000,
    read: false,
    createdAt: serverTimestamp(),
  }));
  await assertSucceeds(db1.doc('users/owner_1/notifications/n_1').update({
    read: true,
  }));
  await assertFails(db1.doc('users/owner_1/notifications/n_1').update({
    text: 'Tampered',
  }));

  await assertSucceeds(db1.doc('users/owner_1/chatMessages/m_1').set({
    userId: 'owner_1',
    sender: 'me',
    text: 'Por favor dale agua al volver.',
    atMs: 1700000000000,
    createdAt: serverTimestamp(),
  }));
  await assertFails(db1.doc('users/owner_1/chatMessages/m_1').update({
    text: 'Edited',
  }));
  await assertFails(db2.collection('users/owner_1/chatMessages').get());
});
