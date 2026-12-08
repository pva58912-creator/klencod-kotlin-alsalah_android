const { onCall, HttpsError } = require('firebase-functions/v2/https');
const { initializeApp } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');
const { getFirestore, FieldValue } = require('firebase-admin/firestore');
initializeApp();
const db = getFirestore();

// لا يعيد كلمة المرور ولا يقبل تعيين role من العميل.
exports.createSchoolAccount = onCall({ enforceAppCheck: true }, async (request) => {
  if (!request.auth || request.auth.token.role !== 'admin') {
    throw new HttpsError('permission-denied', 'هذه العملية للمدير فقط.');
  }
  const { email, temporaryPassword, name, role, studentId, phone } = request.data || {};
  if (!['student', 'parent', 'teacher'].includes(role) || typeof email !== 'string' || typeof temporaryPassword !== 'string' || temporaryPassword.length < 10 || typeof name !== 'string') {
    throw new HttpsError('invalid-argument', 'بيانات الحساب غير مكتملة أو غير صحيحة.');
  }
  try {
    const user = await getAuth().createUser({ email: email.trim(), password: temporaryPassword, displayName: name.trim() });
    await getAuth().setCustomUserClaims(user.uid, { role });
    await db.collection('users').doc(user.uid).set({ role, name: name.trim(), phone: typeof phone === 'string' ? phone : '', active: true, createdAt: FieldValue.serverTimestamp() });
    if (studentId && role === 'parent') await db.collection('students').doc(studentId).update({ parentUid: user.uid });
    return { uid: user.uid };
  } catch (e) {
    if (e instanceof HttpsError) throw e;
    throw new HttpsError('internal', 'تعذر إنشاء الحساب.');
  }
});
