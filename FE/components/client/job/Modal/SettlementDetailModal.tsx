import { Dialog } from '@mui/material'
import { useEffect, useState } from 'react'
import SettlementConfirmModal from './SettlementConfirmModal'
import style from '../style.module.css'
import clientResource from 'services/clientResource'
import { formatCurrency } from 'utils/formats'
import SettlementInputModal from './SettlementInputModal'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
}

const SettlementDetailModal = (props: Props) => {
  const [open, setOpen] = useState(false)
  const [detail, setDetail] = useState<any>({})
  const [openJobSettlementInputModal, setOpenJobSettlementInputModal] = useState(false)
  const fetchDetail = async () => {
    if (props.data.job.jobType == 0) {
      const result = await clientResource.getCaluculateJob(props.data.job.id)
      setDetail(result?.data || {})
    } else {
      const result = await clientResource.getCaluculateOffer(props.data.job.id)
      setDetail(result?.data || {})
    }
  }

  useEffect(() => {
    fetchDetail()
  }, [])
  return (
    <>
      <Dialog open={props.open} onClose={props.onClose} maxWidth="lg">
        <div style={{ position: 'relative' }}>
          <div className={style['increase-head']} style={props.data.job.jobType == 1 ? { paddingBottom: '3px' } : {}}>
            <span>決済内容確認</span>
            {props.data.job.jobType === 1 && (
              <div
                style={{ fontSize: '12px', color: '#da2647', fontWeight: '600', textAlign: 'left', marginTop: '1px' }}
              >
                起用しないキャストが居る場合は人数をご確認のうえ決済へ進んでください
              </div>
            )}
          </div>
          <div className={style['offer-modal']}>
            <div className={style['offer-modal__settlement']}>
              <div className={style['settlement-list']}>
                <dl className={style['settlement-list__list']}>
                  <dt className={style['settlement-list__list--item1']}>案件名</dt>
                  <dd className={style['settlement-list__list--item2__project']}>{props.data.job.jobName}</dd>
                </dl>
                {props.data.job.jobType === 0 && (
                  <dl className={style['settlement-list__list']}>
                    <dt className={style['settlement-list__list--item1']}>募集人数</dt>
                    <dd className={style['settlement-list__list--item2']}>{props.data.job.applicantCount}名</dd>
                  </dl>
                )}
                <dl className={style['settlement-list__list']}>
                  <dt className={style['settlement-list__list--item1']}>起用人数</dt>
                  <dd className={style['settlement-list__list--item2']}>{detail?.count}名</dd>
                </dl>
                <dl className={style['settlement-list__list']}>
                  <dt className={style['settlement-list__list--item1']}>キャスト報酬（総額）</dt>
                  <dd className={style['settlement-list__list--item2']}>
                    {formatCurrency(detail?.remuneration * detail?.count + detail?.addFeeTotal)}円
                  </dd>
                </dl>
                <dl className={style['settlement-list__list']}>
                  <dt className={style['settlement-list__list--item1']}>システム利用料（総額）</dt>
                  <dd className={style['settlement-list__list--item2']}>
                    {formatCurrency(
                      detail?.matchingCommissionCost * (detail?.count - detail?.matchingCommissionFreeCount) +
                        detail?.overMatchingCommissionCost
                    )}
                    円
                  </dd>
                </dl>
                <dl className={style['settlement-list__list']}>
                  <dt className={style['settlement-list__list--item1']}>消費税</dt>
                  <dd className={style['settlement-list__list--item2']}>
                    {formatCurrency(detail?.consumptionTaxCost)}円
                  </dd>
                </dl>
                <dl className={style['settlement-list__list']}>
                  <dt className={style['settlement-list__list--item1__total']}>合計金額</dt>
                  <dd className={style['settlement-list__list--item2__total']}>
                    {formatCurrency(detail?.invoiceAmount)}円
                  </dd>
                </dl>
                {props.data.job.clientPaymentType === 1 &&
                  props.data.job.clientAccountType === 1 &&
                  detail?.invoiceAmount !== 0 && (
                    <dl className={style['settlement-list__list']}>
                      <dt className={style['settlement-list__list--item1']}>対応クレジットカード</dt>
                      <dd className={[style['settlement-list__list--item2__credit'], style['creditcard']].join(' ')}>
                        <img src="/images/client/Credit_Card/credit-card_visa_2x.png" alt="" />
                        <img src="/images/client/Credit_Card/credit-card_master_2x.png" alt="" />
                        <img src="/images/client/Credit_Card/credit-card_jcb_2x.png" alt="" />
                        <img src="/images/client/Credit_Card/credit-card_ameexp_2x.png" alt="" />
                        <img src="/images/client/Credit_Card/credit-card_diners_2x.png" alt="" />
                      </dd>
                    </dl>
                  )}
                {(!(props.data.job.clientPaymentType === 1 && props.data.job.clientAccountType === 1) ||
                  detail?.invoiceAmount === 0) && (
                  <dl className={style['settlement-list__list']}>
                    <dt className={style['settlement-list__list--item1']}>請求書発行</dt>
                    <dd className={[style['settlement-list__list--item2__credit'], style['mf-kessai']].join(' ')}>
                      <img src="/images/client/Credit_Card/logo_mf_kessai_36.png" alt="" />
                    </dd>
                  </dl>
                )}
                <p className={style['settlement-list__text']}>
                  法人の方は、お支払い手続きに「請求書発行（月末締め翌月払い）」と「カード決済」をご利用いただけます。ご希望者に応じてアカウント情報編集から決済方法を選択してください。
                </p>
                <a href="/client/edit" target={'_blank'} className={style['settlement-list__edit']}>
                  アカウント情報を編集する
                </a>
              </div>
            </div>
          </div>
          <div
            className={`${style['modal_bottom_offer']} ${style['modal_bottom_offer--w100']}`}
            style={{ position: 'absolute' }}
          >
            <div className={style['increase-btn']}>
              <a className={style['increase-btn__cancel']} onClick={props.onClose}>
                キャンセル
              </a>
              {props.data.job.clientPaymentType === 1 &&
                props.data.job.clientAccountType === 1 &&
                detail?.invoiceAmount !== 0 && (
                  <a
                    className={style['increase-btn__input-next']}
                    onClick={() => {
                      setOpenJobSettlementInputModal(!openJobSettlementInputModal)
                    }}
                  >
                    カード情報入力
                  </a>
                )}
              {(!(props.data.job.clientPaymentType === 1 && props.data.job.clientAccountType === 1) ||
                detail?.invoiceAmount === 0) && (
                <a
                  className={style['increase-btn__input-next']}
                  onClick={() => {
                    setOpen(!open)
                  }}
                >
                  決済を確定する
                </a>
              )}
            </div>
          </div>
        </div>
      </Dialog>
      {open && (
        <SettlementConfirmModal
          settlement={detail}
          credit={null}
          data={props.data}
          open={open}
          onClose={() => setOpen(false)}
        />
      )}
      {openJobSettlementInputModal && (
        <SettlementInputModal
          open={openJobSettlementInputModal}
          onClose={() => setOpenJobSettlementInputModal(false)}
          settlement={detail}
          data={props.data}
        />
      )}
    </>
  )
}

export default SettlementDetailModal
