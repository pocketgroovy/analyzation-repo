import { Dialog } from '@mui/material'
import { formatCurrency } from 'utils/formats'
import style from '../style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
  settlement: any
  credit?: any
}

const SettlementFinishModal = (props: Props) => {
  const getReceipt = function (settlementId: number, jobToken: string) {
    var key = settlementId + '-' + jobToken
    var encodedKey = window.btoa(encodeURIComponent(encodeURI(key)))
    window.open('/client/receipt/' + encodedKey, '_blank')
  }
  return (
    <>
      <Dialog open={props.open} onClose={props.onClose}>
        <div className={style['blockShow']}>
          <div className={style['increase-head']} style={{ fontWeight: 'bold' }}>
            決済が完了しました
          </div>
          <div className={style['offer-modal']}>
            <div className={style['offer-modal__settlement']}>
              <div className={style['settlement-list']}>
                <div className={style['settlement-list__text']}>
                  <p>
                    ありがとうございました。
                    <br />
                    決済が完了しました。
                    <br />
                    キャストとのメッセージを開始できます。
                  </p>
                </div>
                <div className={style['settlement-list__edit']}>
                  <a href="/contact/" target="_blank">
                    お困りの際は事務局までお問い合わせください。
                  </a>
                </div>
                {props.settlement.creditCompanyName && (
                  <div className={style['settlement-list__receipt']}>
                    <a onClick={() => getReceipt(props.settlement.id, props.settlement?.job?.jobToken)}>領収書の発行</a>
                  </div>
                )}
                <div className={style['settlement-list__completion']}>
                  <dl className={style['project-name']}>
                    <dt>案件名：</dt>
                    <dd>{props.data.job.jobName}</dd>
                  </dl>
                  {props.data.job.jobType == 0 && (
                    <dl>
                      <dt>募集人数：</dt>
                      <dd>{props.data.job.applicantCount}名</dd>
                    </dl>
                  )}
                  <dl>
                    <dt>起用人数：</dt>
                    <dd>{props.settlement.count}名</dd>
                  </dl>
                  <dl>
                    <dt>キャスト報酬（総額）：</dt>
                    <dd>
                      {formatCurrency(
                        props.settlement.remuneration * props.settlement.count + props.settlement.addFeeTotal
                      || 0)}
                      円
                    </dd>
                  </dl>
                  <dl>
                    <dt>システム利用料（総額）：</dt>
                    <dd>
                      {formatCurrency(
                        props.settlement.matchingCommissionCost *
                          (props.settlement.count - props.settlement.matchingCommissionFreeCount) +
                          props.settlement.overMatchingCommissionCost
                      || 0)}
                      円
                    </dd>
                  </dl>
                  <dl>
                    <dt>消費税：</dt>
                    <dd>{formatCurrency(props.settlement.consumptionTaxCost)}円</dd>
                  </dl>
                  {props.settlement.creditCompanyName && (
                    <dl>
                      <dt>クレジットカード会社：</dt>
                      <dd>{props.settlement.creditCompanyName}</dd>
                    </dl>
                  )}
                  <dl className={style['total-money']}>
                    <dt className={style['total-money__item1']}>決済金額（税込）</dt>
                    <dd className={style['total-money__item2']}>{formatCurrency(props.settlement.invoiceAmount)}円</dd>
                  </dl>
                </div>
              </div>
            </div>
          </div>
          <div className={style['modal_bottom_offer']}>
            <div className={style['increase-btn']}>
              <a className={style['increase-btn__input-next']} onClick={()=>{props.onClose; window.location.reload()}}>
                完了
              </a>
            </div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default SettlementFinishModal
