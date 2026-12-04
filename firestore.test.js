const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const SAMPLE_AVATAR = {
  style: "mii",
  skinHex: "#FAD4B8",
  hairStyle: 2,
  hairHex: "#2C1B18",
  eyeStyle: 1,
  eyebrowStyle: 0,
  mouthStyle: 1,
  accessory: 3,
  outfitHex: "#F4B400",
};

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("public_profiles").where("discoverable", "==", true).get());
  await assertFails(unauthDb.collection("conversations").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("stories").where("active", "==", true).get());
  await assertFails(unauthDb.collection("watch_rooms").where("active", "==", true).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "mustard_alice",
      displayName: "Alice",
      pinHash: "1234",
      walletBalanceCents: 5000,
      selectedBackgroundId: 0,
      discoveredEggs: [],
      connectedNetworks: ["signal"],
      avatarConfig: SAMPLE_AVATAR,
      createdAt: past,
    })
  );
});

test("Owner can create and partially update private user account, friends, family, and gifts; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "mustard_alice",
      displayName: "Alice",
      pinHash: "a1b2c3d4",
      walletBalanceCents: 5000,
      selectedBackgroundId: 12,
      disappearingHours: 24,
      discoveredEggs: ["egg_01"],
      connectedNetworks: ["signal", "discord"],
      avatarConfig: SAMPLE_AVATAR,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedBackgroundId: 42,
      discoveredEggs: ["egg_01", "egg_02"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp & shadow ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or modify Alice's private user account
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ walletBalanceCents: 999999 }));

  // Family Bloodline & Money Gift subcollections
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("family").doc("fam_mom").set({
      ownerId: ALICE_UID,
      relation: "Mom",
      name: "Mama Mustard",
      linkedUsername: "mama_m",
      note: "Always brings snacks",
      avatarConfig: SAMPLE_AVATAR,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("family").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gifts").doc("gift_1").set({
      ownerId: ALICE_UID,
      recipientName: "Mama Mustard",
      recipientUsername: "mama_m",
      amountCents: 1500,
      wrapStyle: "red_envelope",
      note: "Coffee treat!",
      direction: "sent",
      createdAt: past,
    })
  );

  // Friend entry
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc("friend_bob").set({
      ownerId: ALICE_UID,
      targetUid: BOB_UID,
      targetUsername: "bob_cool",
      targetDisplayName: "Bob",
      status: "friend",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Public profiles support discoverable list query, block self-badge escalation and unfiltered list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Self-assigning verified badge on create must fail
  await assertFails(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "mustard_alice",
      displayName: "Alice",
      bio: "Hello!",
      badgeType: "verified",
      discoverable: true,
      followersCount: 0,
      followingCount: 0,
      avatarConfig: SAMPLE_AVATAR,
      createdAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "mustard_alice",
      displayName: "Alice",
      bio: "Hello!",
      badgeType: "none",
      discoverable: true,
      followersCount: 0,
      followingCount: 0,
      avatarConfig: SAMPLE_AVATAR,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Filtered query succeeds, unfiltered fails
  await assertSucceeds(bobDb.collection("public_profiles").where("discoverable", "==", true).get());
  await assertFails(bobDb.collection("public_profiles").get());

  // Bob can increment followersCount, cannot change Alice's bio
  await assertSucceeds(
    bobDb.collection("public_profiles").doc(ALICE_UID).update({
      followersCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("public_profiles").doc(ALICE_UID).update({
      bio: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Conversations & Messages enforce memberUids, discoverable school groups, checkmarks, and reject @DocumentId id", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Private direct bridge chat
  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").set({
      ownerId: ALICE_UID,
      title: "Signal Bridge • Bob",
      convType: "bridge",
      network: "signal",
      backgroundId: 5,
      memberUids: [ALICE_UID],
      lastMessageText: "Hey!",
      lastMessageCheckmark: "sent",
      discoverableGroup: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject payload containing @DocumentId 'id'
  await assertFails(
    aliceDb.collection("conversations").doc("conv_bad").set({
      id: "conv_bad",
      ownerId: ALICE_UID,
      title: "Bad",
      convType: "direct",
      network: "whatmustard",
      backgroundId: 0,
      memberUids: [ALICE_UID],
      lastMessageText: "Hi",
      lastMessageCheckmark: "sent",
      discoverableGroup: false,
      createdAt: past,
    })
  );

  // Alice queries her own conversations; Bob cannot read conv_1
  await assertSucceeds(aliceDb.collection("conversations").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(bobDb.collection("conversations").doc("conv_1").get());
  await assertFails(bobDb.collection("conversations").get());

  // Message inside conv_1 (game_invite + shop_item)
  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").collection("messages").doc("msg_1").set({
      conversationId: "conv_1",
      senderId: ALICE_UID,
      senderUsername: "mustard_alice",
      text: "Check out this mini game!",
      messageType: "game_invite",
      checkmark: "delivered",
      gameMoveData: "8ball:ready",
      memberUids: [ALICE_UID],
      discoverable: false,
      createdAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").collection("messages").doc("msg_shop").set({
      conversationId: "conv_1",
      senderId: ALICE_UID,
      senderUsername: "mustard_alice",
      text: "I'm getting Takis Family Size — 11,07€!",
      messageType: "shop_item",
      checkmark: "delivered",
      gameMoveData: "shop:takis_family",
      memberUids: [ALICE_UID],
      discoverable: false,
      createdAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_tg").set({
      ownerId: ALICE_UID,
      title: "Telegram Squad",
      convType: "bridge",
      network: "telegram",
      backgroundId: 1,
      memberUids: [ALICE_UID],
      lastMessageText: "Connected via Telegram!",
      lastMessageCheckmark: "sent",
      discoverableGroup: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("conversations").doc("conv_1").collection("messages")
      .where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("conversations").doc("conv_1").collection("messages").get());

  // School discoverable group
  await assertSucceeds(
    aliceDb.collection("conversations").doc("school_cs101").set({
      ownerId: ALICE_UID,
      title: "Oakridge CS 101 Study Hall",
      convType: "school",
      network: "whatmustard",
      schoolTag: "CS 101 • Grade 11",
      backgroundId: 120,
      memberUids: [ALICE_UID],
      lastMessageText: "Welcome to study hall!",
      lastMessageCheckmark: "read",
      discoverableGroup: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(bobDb.collection("conversations").where("discoverableGroup", "==", true).get());
  await assertSucceeds(
    bobDb.collection("conversations").doc("school_cs101").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Stories & Watch Rooms enforce active filter and owner permissions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("stories").doc("story_1").set({
      authorId: ALICE_UID,
      authorUsername: "mustard_alice",
      caption: "Filter #244 + Bg #310!",
      filterId: 244,
      backgroundId: 310,
      stickerText: "NO PHONE NEEDED",
      active: true,
      viewCount: 0,
      avatarConfig: SAMPLE_AVATAR,
      createdAt: past,
    })
  );
  await assertSucceeds(bobDb.collection("stories").where("active", "==", true).get());
  await assertFails(bobDb.collection("stories").get());
  await assertFails(bobDb.collection("stories").doc("story_1").delete());

  await assertSucceeds(
    aliceDb.collection("watch_rooms").doc("room_1").set({
      hostId: ALICE_UID,
      hostUsername: "mustard_alice",
      title: "Lo-Fi Study Stream",
      youtubeVideoId: "jfKfPfyJRdk",
      playing: true,
      positionSeconds: 15,
      viewerCount: 2,
      active: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(bobDb.collection("watch_rooms").where("active", "==", true).get());
  await assertFails(bobDb.collection("watch_rooms").get());
  await assertFails(bobDb.collection("watch_rooms").doc("room_1").delete());
});
