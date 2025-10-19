import { Dialog } from '@mui/material'
import { useState } from 'react'
import clientResource from 'services/clientResource'
import { formatCurrency } from 'utils/formats'
import LoadingWave from '~/common/Loading/LoadingWave'
import style from '../style.module.css'
import SettlementFinishModal from './SettlementFinishModal'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
  settlement?: any
  credit?: any
}
export interface Settlement {
  key: string
  value: string
  hidden?: boolean
  class: string[]
}

const SettlementConfirmModal = (props: Props) => {
  const [openJobSettlementFinishModal, setOpenJobSettlementFinishModal] = useState(false)
  const [resultPay, setResultPay] = useState({})
  const [showLoading, setShowLoading] = useState(false)

  const SettlementList: Settlement[] = [
    {
      key: '案件名',
      value: props.data.job.jobName,
      class: ['settlement-list__list--item1', 'settlement-list__list--item2'],
    },
    {
      key: '募集人数',
      value: `${props.data.job.applicantCount}名`,
      hidden: props.data.job.jobType != 0,
      class: ['settlement-list__list--item1', 'settlement-list__list--item2'],
    },
    {
      key: '起用人数',
      value: `${props.settlement?.count}名`,
      class: ['settlement-list__list--item1', 'settlement-list__list--item2'],
    },
    {
      key: 'キャスト報酬（総額）',
      value: `${formatCurrency(props.settlement?.remuneration * props?.settlement?.count + props?.settlement?.addFeeTotal)}円`,
      class: ['settlement-list__list--item1', 'settlement-list__list--item2'],
    },
    {
      key: 'システム利用料（総額）',
      value: `${
        formatCurrency(props?.settlement?.matchingCommissionCost *
          (props?.settlement?.count - props?.settlement?.matchingCommissionFreeCount) +
        props?.settlement?.overMatchingCommissionCost)
      }円`,
      class: ['settlement-list__list--item1', 'settlement-list__list--item2'],
    },
    {
      key: '消費税',
      value: `${formatCurrency(props?.settlement?.consumptionTaxCost)}円`,
      class: ['settlement-list__list--item1', 'settlement-list__list--item2'],
    },
    {
      key: '合計金額',
      value: `${formatCurrency(props?.settlement?.invoiceAmount)}円`,
      class: ['settlement-list__list--item1__total', 'settlement-list__list--item2__total'],
    },
    {
      key: '決済方法',
      value: props?.credit?.creditCompanyName ? 'カード決済' : '請求書決済',
      class: ['settlement-list__list--item1', 'settlement-list__list--item2__project'],
    },
  ]

  const handleOpenJobSettlementFinishModal = async () => {
    setShowLoading(true)
    const result = await clientResource.pay(props.data.job.id, props.credit)
    setShowLoading(false)
    if (result.data.result) {
      setResultPay(result.data.result)
      setOpenJobSettlementFinishModal(true)
    }
  }

  return (
    <>
      <Dialog open={props.open} onClose={props.onClose} style={{overflowY: 'auto'}}>
        <div className={style['block']}>
          <div className={style['increase-head']} style={{ fontWeight: 'bold' }}>
            決済を確定します。
          </div>
          <div className={style['offer-modal']} style={{display: 'unset'}}>
            <div className={style['offer-modal__settlement']}>
              <div className={style['settlement-list']}>
                {SettlementList.map(
                  (item, index: number) =>
                    !item.hidden && (
                      <dl key={index} className={style['settlement-list__list']}>
                        <dt className={style[item.class[0]]}>{item.key}</dt>
                        <dd className={style[item.class[1]]}>{item.value}</dd>
                      </dl>
                    )
                )}
                <p className={style['settlement-list__text']}>
                  決済確定後は、キャストのステータスを変更できなくなります。
                  <br />
                  決済を確定してもよろしいですか？
                </p>
              </div>
            </div>
          </div>
          <div className={style['modal_bottom_offer']}>
            <div className={style['increase-btn']}>
              <a className={style['increase-btn__cancel']} onClick={props.onClose}>
                戻る
              </a>
              <a className={style['increase-btn__input-next']} onClick={handleOpenJobSettlementFinishModal}>
                はい
              </a>
            </div>
          </div>
        </div>
      </Dialog>
      {openJobSettlementFinishModal && <SettlementFinishModal
        settlement={resultPay}
        data={props.data}
        open={openJobSettlementFinishModal}
        onClose={() => setOpenJobSettlementFinishModal(false)}
      />}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default SettlementConfirmModal
