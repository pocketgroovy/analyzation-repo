export enum EAccountNameType {
  LEGAL = 'LEGAL',
  PERSONAL = 'PERSONAL',
}
export interface IIncreaseRemuneration {
  remunerationId: number
  addFee: number
  increaseFlag: boolean
  increaseCondition: string
  updateOrderId: number
  remuneration: number
  serviceFee: number
  balance: number
}

export interface IPaymentDetail {
  jobId: number
  jobName: string
  jobToken: string
  jobType: number
  subscriberId: number
  offerId: number
  clientName: string
  clientUrl: string
  castFeeRatio: number
  approvalDate: string
  serviceCastFee: number
  operationEndDatetime: string
  paymentDueDate: string
  accountHolderName: string
  accountHolderNameKana: string
  accountNameType: EAccountNameType
  appearanceFee: number
  hasTaxCode: boolean
  remuneration: number
  serviceFee: number
  balance: number
  modelName: string
  profileCode: string
  inProduction: boolean
  remunerationId: number
  addFee: number
  increaseFlag: boolean
  increaseCondition: string
  updateOrderId: number
  increaseRemunerations: Array<IIncreaseRemuneration>
  increaseType: number
  transactionDatetime: string
}
