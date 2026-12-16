import type { RoleStaff, StaffResponse } from '../types';

export const ROLE_LABEL: Record<RoleStaff, string> = {
  ADMIN: 'Admin',
  KOORDINATOR_ZOOKEEPER: 'Koordinator Zookeeper',
  ZOOKEEPER: 'Zookeeper',
  DOKTER_HEWAN: 'Dokter Hewan',
  STAF_GUDANG: 'Staf Gudang',
  KEPALA_GUDANG: 'Kepala Gudang',
};

/**
 * Pewarisan peran sesuai docs/API.md:
 * - KOORDINATOR_ZOOKEEPER mewarisi hak ZOOKEEPER
 * - KEPALA_GUDANG mewarisi hak STAF_GUDANG
 */
export function hasRole(user: StaffResponse | null, ...allowed: RoleStaff[]): boolean {
  if (!user) return false;
  if (allowed.length === 0) return true;
  if (allowed.includes(user.role)) return true;
  if (user.role === 'KOORDINATOR_ZOOKEEPER' && allowed.includes('ZOOKEEPER')) return true;
  if (user.role === 'KEPALA_GUDANG' && allowed.includes('STAF_GUDANG')) return true;
  return false;
}

export function isExactRole(user: StaffResponse | null, ...allowed: RoleStaff[]): boolean {
  if (!user) return false;
  return allowed.includes(user.role);
}
