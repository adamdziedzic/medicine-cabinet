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

export interface CreateMedicationRequest {
  dosageSchedule?: Record<string, DosageSlotRequest>;
  /** @minLength 1 */
  name: string;
  /**
   * @format int32
   * @min 0
   */
  stock?: number;
}

export interface DosageSlotRequest {
  /** @format int32 */
  hour?: number;
  /** @format int32 */
  quantity?: number;
}

export interface DosageSlotResponse {
  /** @format int32 */
  hour?: number;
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
  /**
   * @format int32
   * @min 0
   * @max 23
   */
  hour?: number;
  /** @minLength 1 */
  slotName: string;
}
