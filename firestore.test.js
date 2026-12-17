const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');
const { test, before, after, beforeEach } = require('node:test');
const fs = require('node:fs');

const PROJECT_ID = process.env.GCP_PROJECT || 'demo-no-project';
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
const emulatorPort = parseInt(emulatorPortStr, 10);

const ALICE_UID = 'owner_1';
const BOB_UID = 'owner_2';
const pastTs = () => new Date(Date.now() - 1000);
const futureTs = () => new Date(Date.now() + 60000);

let testEnv;

before(async () => {
  const rules = fs.readFileSync('./firestore.rules', 'utf8');
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

function ownerCtx(uid = ALICE_UID) {
  return testEnv.authenticatedContext(uid);
}

function unauthCtx() {
  return testEnv.unauthenticatedContext();
}

function validWorkspace(userId = ALICE_UID) {
  return {
    userId,
    theme: 'light',
    plan: 'estandar',
    cycle: 1,
    startedAt: '2026-12-15',
    brandName: 'PaseaCosta',
    whatsapp: '573000000000',
    adminPin: '2398',
    seeded: true,
    displayName: 'María López',
    email: 'maria@example.com',
    photoUrl: 'https://example.com/avatar.jpg',
    createdAt: pastTs(),
    updatedAt: pastTs(),
  };
}

function validPet(userId = ALICE_UID) {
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
    createdAt: pastTs(),
    updatedAt: pastTs(),
  };
}

function validEmployee(userId = ALICE_UID) {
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
    policeVerified: true,
    canineFirstAidCertified: true,
    createdAt: pastTs(),
    updatedAt: pastTs(),
  };
}

function validWalk(userId = ALICE_UID) {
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
    createdAt: pastTs(),
    updatedAt: pastTs(),
  };
}

test('unauthenticated users cannot read or write any collection', async () => {
  const db = unauthCtx().firestore();
  await assertFails(db.doc(`users/${ALICE_UID}`).get());
  await assertFails(db.doc(`users/${ALICE_UID}`).set(validWorkspace(ALICE_UID)));
  await assertFails(db.collection(`users/${ALICE_UID}/pets`).get());
  await assertFails(db.doc(`users/${ALICE_UID}/pets/p_1`).set(validPet(ALICE_UID)));
  await assertFails(db.collection(`users/${ALICE_UID}/walks`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/employees`).get());
});

test('owner can create, read, update workspace and cannot list /users or access another user', async () => {
  const db1 = ownerCtx(ALICE_UID).firestore();
  const db2 = ownerCtx(BOB_UID).firestore();

  await assertSucceeds(db1.doc(`users/${ALICE_UID}`).set(validWorkspace(ALICE_UID)));
  await assertSucceeds(db1.doc(`users/${ALICE_UID}`).get());
  await assertSucceeds(db1.doc(`users/${ALICE_UID}`).update({
    theme: 'dark',
    plan: 'premium',
    cycle: 3,
    displayName: 'María Costeña',
    email: 'maria.costena@example.com',
    photoUrl: '',
    updatedAt: pastTs(),
  }));

  // Tampered future timestamp fails
  await assertFails(db1.doc(`users/${ALICE_UID}`).update({
    theme: 'light',
    updatedAt: futureTs(),
  }));

  // Oversized displayName (> 80 chars) fails
  await assertFails(db1.doc(`users/${ALICE_UID}`).update({
    displayName: 'A'.repeat(81),
    updatedAt: pastTs(),
  }));

  // Invalid PIN (< 4 chars) fails
  await assertFails(db1.doc(`users/${ALICE_UID}`).update({
    adminPin: '12',
    updatedAt: pastTs(),
  }));

  // Listing /users is denied
  await assertFails(db1.collection('users').get());

  // Cross-user access fails
  await assertFails(db2.doc(`users/${ALICE_UID}`).get());
  await assertFails(db2.doc(`users/${ALICE_UID}`).update({ theme: 'light', updatedAt: pastTs() }));
  await assertFails(db2.doc(`users/${ALICE_UID}`).delete());
});

test('pets and clients subcollection CRUD enforces owner, validation, and isolation', async () => {
  const db1 = ownerCtx(ALICE_UID).firestore();
  const db2 = ownerCtx(BOB_UID).firestore();

  await assertSucceeds(db1.doc(`users/${ALICE_UID}/pets/p_1`).set(validPet(ALICE_UID)));
  await assertSucceeds(db1.collection(`users/${ALICE_UID}/pets`).get());
  await assertSucceeds(db1.collection(`users/${ALICE_UID}/pets`).where('mine', '==', false).limit(1).get());
  await assertSucceeds(db1.doc(`users/${ALICE_UID}/pets/p_1`).update({
    name: 'Max',
    updatedAt: pastTs(),
  }));

  // Extra @DocumentId `id` field is rejected
  await assertFails(db1.doc(`users/${ALICE_UID}/pets/p_extra`).set({
    ...validPet(ALICE_UID),
    id: 'p_extra',
  }));

  // Changing userId fails
  await assertFails(db1.doc(`users/${ALICE_UID}/pets/p_1`).update({
    userId: BOB_UID,
    updatedAt: pastTs(),
  }));

  // Empty name fails
  await assertFails(db1.doc(`users/${ALICE_UID}/pets/p_bad`).set({
    ...validPet(ALICE_UID),
    name: '',
  }));

  // Cross-user read/list/delete fails
  await assertFails(db2.collection(`users/${ALICE_UID}/pets`).get());
  await assertFails(db2.doc(`users/${ALICE_UID}/pets/p_1`).delete());

  await assertSucceeds(db1.doc(`users/${ALICE_UID}/pets/p_1`).delete());
});

test('employees and walks subcollections enforce enums, ranges, and isolation', async () => {
  const db1 = ownerCtx(ALICE_UID).firestore();
  const db2 = ownerCtx(BOB_UID).firestore();

  await assertSucceeds(db1.doc(`users/${ALICE_UID}/employees/e_1`).set(validEmployee(ALICE_UID)));
  await assertSucceeds(db1.collection(`users/${ALICE_UID}/employees`).get());
  await assertSucceeds(db1.doc(`users/${ALICE_UID}/employees/e_1`).update({
    status: 'inactive',
    policeVerified: true,
    canineFirstAidCertified: false,
    updatedAt: pastTs(),
  }));

  // Invalid status or credential type fails
  await assertFails(db1.doc(`users/${ALICE_UID}/employees/e_1`).update({
    status: 'fired',
    updatedAt: pastTs(),
  }));
  await assertFails(db1.doc(`users/${ALICE_UID}/employees/e_1`).update({
    policeVerified: 'yes',
    updatedAt: pastTs(),
  }));

  await assertSucceeds(db1.doc(`users/${ALICE_UID}/walks/w_1`).set(validWalk(ALICE_UID)));
  await assertSucceeds(db1.collection(`users/${ALICE_UID}/walks`).get());
  await assertSucceeds(db1.doc(`users/${ALICE_UID}/walks/w_1`).update({
    status: 'active',
    trackIdx: 12,
    distance: 0.72,
    updatedAt: pastTs(),
  }));

  // Invalid rating (> 5) fails
  await assertFails(db1.doc(`users/${ALICE_UID}/walks/w_1`).update({
    rating: 6,
    updatedAt: pastTs(),
  }));

  // Invalid slot fails
  await assertFails(db1.doc(`users/${ALICE_UID}/walks/w_bad`).set({
    ...validWalk(ALICE_UID),
    slot: 'n1',
  }));

  await assertFails(db2.collection(`users/${ALICE_UID}/walks`).get());
});

test('notifications and chatMessages enforce owner, queries, and immutability rules', async () => {
  const db1 = ownerCtx(ALICE_UID).firestore();
  const db2 = ownerCtx(BOB_UID).firestore();

  await assertSucceeds(db1.doc(`users/${ALICE_UID}/notifications/n_1`).set({
    userId: ALICE_UID,
    text: 'Paseo iniciado para Rocky',
    atMs: 1700000000000,
    read: false,
    createdAt: pastTs(),
  }));
  await assertSucceeds(
    db1.collection(`users/${ALICE_UID}/notifications`).orderBy('atMs', 'desc').limit(30).get()
  );
  await assertSucceeds(db1.doc(`users/${ALICE_UID}/notifications/n_1`).update({
    read: true,
  }));
  await assertFails(db1.doc(`users/${ALICE_UID}/notifications/n_1`).update({
    text: 'Tampered',
  }));

  await assertSucceeds(db1.doc(`users/${ALICE_UID}/chatMessages/m_1`).set({
    userId: ALICE_UID,
    sender: 'me',
    text: 'Por favor dale agua al volver.',
    atMs: 1700000000000,
    createdAt: pastTs(),
  }));
  await assertSucceeds(
    db1.collection(`users/${ALICE_UID}/chatMessages`).orderBy('atMs', 'asc').limit(40).get()
  );
  await assertFails(db1.doc(`users/${ALICE_UID}/chatMessages/m_1`).update({
    text: 'Edited',
  }));
  await assertFails(db2.collection(`users/${ALICE_UID}/chatMessages`).get());
});
