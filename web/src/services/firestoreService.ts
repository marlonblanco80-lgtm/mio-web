import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  onSnapshot,
  orderBy,
  query,
  setDoc,
  updateDoc,
} from 'firebase/firestore';
import { db } from '../firebase';
import {
  CuentaItem,
  MovimientoItem,
  UserProfile,
  calcularResumenCuenta,
} from '../types';

export type TipoColeccion = 'debts' | 'loans';

export function subscribeProfile(
  uid: string,
  defaultProfile: Partial<UserProfile>,
  onUpdate: (profile: UserProfile) => void
) {
  const ref = doc(db, 'users', uid);
  return onSnapshot(ref, async (snap) => {
    if (snap.exists()) {
      const data = snap.data() as Partial<UserProfile>;
      onUpdate({
        nombre: data.nombre ?? defaultProfile.nombre ?? '',
        email: data.email ?? defaultProfile.email ?? '',
        telefono: data.telefono ?? '',
        ciudad: data.ciudad ?? '',
        fechaNacimiento: data.fechaNacimiento ?? null,
        fotoUrl: data.fotoUrl ?? defaultProfile.fotoUrl ?? '',
        notificaciones: data.notificaciones ?? true,
      });
    } else {
      const initial: UserProfile = {
        nombre: defaultProfile.nombre ?? '',
        email: defaultProfile.email ?? '',
        telefono: '',
        ciudad: '',
        fechaNacimiento: null,
        fotoUrl: defaultProfile.fotoUrl ?? '',
        notificaciones: true,
      };
      await setDoc(ref, initial);
      onUpdate(initial);
    }
  });
}

export async function saveProfile(uid: string, profile: UserProfile) {
  const ref = doc(db, 'users', uid);
  await setDoc(ref, profile, { merge: true });
}

export function subscribeCuentas(
  uid: string,
  tipo: TipoColeccion,
  onUpdate: (items: CuentaItem[]) => void
) {
  const colRef = collection(db, 'users', uid, tipo);
  const q = query(colRef, orderBy('fechaCreacion', 'desc'));
  return onSnapshot(q, (snap) => {
    const items = snap.docs.map((d) => ({
      ...(d.data() as Omit<CuentaItem, 'id'>),
      id: d.id,
    }));
    onUpdate(items);
  });
}

export function subscribeCuentaById(
  uid: string,
  tipo: TipoColeccion,
  id: string,
  onUpdate: (item: CuentaItem | null) => void
) {
  const ref = doc(db, 'users', uid, tipo, id);
  return onSnapshot(ref, (snap) => {
    if (!snap.exists()) {
      onUpdate(null);
      return;
    }
    onUpdate({
      ...(snap.data() as Omit<CuentaItem, 'id'>),
      id: snap.id,
    });
  });
}

export async function saveCuenta(
  uid: string,
  tipo: TipoColeccion,
  cuenta: Omit<CuentaItem, 'id'>,
  existingId?: string
): Promise<string> {
  if (existingId) {
    const ref = doc(db, 'users', uid, tipo, existingId);
    const { saldoPendiente } = calcularResumenCuenta({ ...cuenta, id: existingId });
    const fechaFinalizacion =
      saldoPendiente <= 0
        ? cuenta.fechaFinalizacion ?? Date.now()
        : null;
    await updateDoc(ref, {
      ...cuenta,
      fechaFinalizacion,
    });
    return existingId;
  } else {
    const colRef = collection(db, 'users', uid, tipo);
    const newRef = doc(colRef);
    await setDoc(newRef, cuenta);
    return newRef.id;
  }
}

export async function deleteCuenta(uid: string, tipo: TipoColeccion, id: string) {
  const ref = doc(db, 'users', uid, tipo, id);
  await deleteDoc(ref);
}

export async function addMovimiento(
  uid: string,
  tipo: TipoColeccion,
  cuentaId: string,
  movimiento: MovimientoItem
) {
  const ref = doc(db, 'users', uid, tipo, cuentaId);
  const snap = await getDoc(ref);
  if (!snap.exists()) return;
  const data = snap.data() as Omit<CuentaItem, 'id'>;
  const movimientos = [movimiento, ...(data.movimientos ?? [])];
  const updated: CuentaItem = { ...data, id: cuentaId, movimientos };
  const { saldoPendiente } = calcularResumenCuenta(updated);
  const fechaFinalizacion =
    saldoPendiente <= 0
      ? data.fechaFinalizacion ?? Date.now()
      : null;

  await updateDoc(ref, {
    movimientos,
    fechaFinalizacion,
  });
}

export async function deleteMovimiento(
  uid: string,
  tipo: TipoColeccion,
  cuentaId: string,
  movimientoId: string
) {
  const ref = doc(db, 'users', uid, tipo, cuentaId);
  const snap = await getDoc(ref);
  if (!snap.exists()) return;
  const data = snap.data() as Omit<CuentaItem, 'id'>;
  const movimientos = (data.movimientos ?? []).filter((m) => m.id !== movimientoId);
  const updated: CuentaItem = { ...data, id: cuentaId, movimientos };
  const { saldoPendiente } = calcularResumenCuenta(updated);
  const fechaFinalizacion =
    saldoPendiente <= 0
      ? data.fechaFinalizacion ?? Date.now()
      : null;

  await updateDoc(ref, {
    movimientos,
    fechaFinalizacion,
  });
}
