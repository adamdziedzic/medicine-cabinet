/* eslint-disable */
/* tslint:disable */
// @ts-nocheck
/*
 * ---------------------------------------------------------------
 * ## THIS FILE WAS GENERATED VIA SWAGGER-TYPESCRIPT-API        ##
 * ##                                                           ##
 * ## AUTHOR: acacode                                           ##
 * ## SOURCE: https://github.com/acacode/swagger-typescript-api ##
 * ---------------------------------------------------------------
 */

export interface AddStockRequest {
  /**
   * @format int32
   * @min 1
   */
  amount?: number;
}

export interface AuditLogResponse {
  description?: string;
  eventType?: string;
  id?: string;
  slotName?: string;
  timestamp?: string;
}

export interface CreateMedicationRequest {
  dosageSchedule?: Record<string, number>;
  dose?: string;
  /** @minLength 1 */
  name: string;
  /**
   * @format int32
   * @min 1
   */
  packageSize?: number;
  /**
   * @format int32
   * @min 0
   */
  stock?: number;
}

export interface DosageSlotResponse {
  /** @format int32 */
  quantity?: number;
}

export interface LoginRequest {
  /** @minLength 1 */
  password: string;
}

export interface MedicationResponse {
  /** @format int32 */
  daysRemaining?: number;
  dosageSchedule?: Record<string, DosageSlotResponse>;
  dose?: string;
  id?: string;
  name?: string;
  /** @format int32 */
  packageSize?: number;
  /** @format int32 */
  stock?: number;
}

export interface PushSubscriptionRequest {
  /** @minLength 1 */
  p256dh: string;
  /** @minLength 1 */
  auth: string;
  /** @minLength 1 */
  endpoint: string;
}

export interface TakeDoseBatchRequest {
  /** @minLength 1 */
  slotName: string;
}

export interface UpdateMedicationRequest {
  dosageSchedule?: Record<string, number>;
  dose?: string;
  /** @minLength 1 */
  name: string;
  /**
   * @format int32
   * @min 1
   */
  packageSize?: number;
  /**
   * @format int32
   * @min 0
   */
  stock?: number;
}
