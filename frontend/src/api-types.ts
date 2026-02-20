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
  /** @minLength 1 */
  name: string;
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

export interface IssueCreationRequest {
  /** @minLength 1 */
  title: string;
}

export interface IssueResponse {
  id?: string;
  title?: string;
}

export interface MedicationResponse {
  dosageSchedule?: Record<string, DosageSlotResponse>;
  id?: string;
  name?: string;
  /** @format int32 */
  stock?: number;
}

export interface TakeDoseBatchRequest {
  /** @minLength 1 */
  slotName: string;
}
