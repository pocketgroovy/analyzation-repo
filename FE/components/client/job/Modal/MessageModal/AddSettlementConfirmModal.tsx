import { Dialog } from '@mui/material'
import { useState } from 'react'
import clientResource from 'services/clientResource'
import { formatCurrency } from 'utils/formats'
import ErrorMessage from '~/client/error/ErrorMessage'
import InvoiceModalSuccess from '~/client/error/InvoiceModalSuccess'
import LoadingWave from '~/common/Loading/LoadingWave'
import style from './style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
  settlement?: any
  credit?: any
  subscriber: any
  messageId: any
}

const AddSettlementConfirmModal = (props: Props) => {
  const [openJobSettlementFinishModal, setOpenJobSettlementFinishModal] = useState(false)
  const [error, setError] = useState(false)
  const [showLoading, setShowLoading] = useState(false)

  const replaceCardNumber = function (number: any) {
    let chenged = ''
    if (number != null) {
      for (var i = 0; i < number.length; i++) {
        chenged = chenged + '*'
        if (number.length - chenged.length == 4) {
          return chenged + number.substr(-4)
        }
      }
    }
    return chenged
  }

  const handleOpenJobSettlementFinishModal = async () => {
    setShowLoading(true)
    const result = await clientResource.updatePayment(props.credit, props.messageId)
    setShowLoading(false)
    if (result.data.result) {
      setOpenJobSettlementFinishModal(true)
    } else {
      setError(true)
    }
  }

  return (
    <>
      <Dialog 
        open={props.open} 
        onClose={props.onClose} 
        style={{ overflowY: 'auto' }} 
        maxWidth={'md'} 
        PaperProps={{
            sx: {
            width: "600px",
            },}}
        >
        <div className={style['block']}>
          <div className={style['modal-header']}>決済内容の確認</div>
          <section className={[style['modal-body'], style['form']].join(' ')}>
            <div className="settlement-modal-top-wrap">
                <div className="title">{props.data.job.jobName}</div>
                <div className="id">
                <span>案件ID：</span>
                {props.data.job.jobToken}
                </div>
            </div>
            <div className="settlement-modal-cast-data no-cast-img">
                <div className="data">
                <div className="name">
                    <span>キャスト名：</span>
                    {props.subscriber.nickname}
                </div>
                <div className="code">
                    <span>プロフィールコード：</span>
                    {props.subscriber.profileCode}
                </div>
                </div>
            </div>
            <table className="table-modal-increase" style={{marginLeft: '10px'}}>
                <tr>
                  <th style={{textAlign: 'left'}}>
                    <p style={{display: 'inline-block'}}>増額報酬</p>
                    {props.settlement?.increaseType == 2 && <p style={{display: 'inline-block'}}>（税込）</p>}
                  </th>
                  <td>{formatCurrency(props.settlement?.remuneration)} 円</td>
                </tr>
                <tr>
                <th style={{textAlign: 'left'}}>増額条件</th>
                <td style={{ whiteSpace: 'pre-wrap', textAlign: 'left' }}>{props.settlement?.increaseCondition}</td>
                </tr>
                <tr>
                <th style={{textAlign: 'left'}}>
                    <th style={{textAlign: 'left'}}>
                    <p style={{display: 'inline-block'}}>システム利用料</p>
                      {props.settlement?.increaseType == 2 && <p style={{display: 'inline-block'}}>（税込）</p>}
                      </th>
                    <a href="https://guide.cloudcasting.jp/charge/" rel="noreferrer" className="icon-link" target="_blank">
                    <span className="icon-quest"></span>
                    </a>
                </th>
                <td>
                    {formatCurrency(
                    props.settlement?.matchingCommissionCost *
                        (props.settlement?.count - props.settlement?.matchingCommissionFreeCount) +
                        props.settlement?.overMatchingCommissionCost
                    )}{' '}
                    円
                </td>
                </tr>
                {props.settlement?.increaseType != 2 && (
                  <tr>
                    <th style={{textAlign: 'left'}}>消費税</th>
                    <td>{formatCurrency(props.settlement?.consumptionTaxCost)} 円</td>
                </tr>
                )}
                <tr>
                <th className="th-goukei" style={{textAlign: 'left'}}>合計（税込）</th>
                <td className="td-goukei">{formatCurrency(props.settlement?.invoiceAmount)} 円</td>
                </tr>
            </table>

            <table className={style['table-modal-increase']}>
                <tr>
                <th style={{textAlign: 'left'}}>お支払い方法</th>
                <td>カード決済</td>
                </tr>
                <tr>
                <th style={{textAlign: 'left'}}>お支払いカード情報</th>
                <td>
                    カード番号{replaceCardNumber(props.credit?.number)}
                    <br />
                    有効期限 {props.credit?.limitMonth}月 20{props.credit?.limitYear}年<br />
                    カード会社 {props.credit?.creditCompanyName}
                </td>
                </tr>
            </table>
          </section>
          <div className={style['modal_bottom_offer']}>
            <div className={style['increase-btn']}>
              <a className={style['increase-btn__input-next']} onClick={handleOpenJobSettlementFinishModal}>
                この内容で決済する
              </a>
              <a className={style['btn__back']} style={{marginLeft: '10px'}} onClick={props.onClose}>
                戻る
              </a>
            </div>
          </div>
        </div>
      </Dialog>
      {openJobSettlementFinishModal && <InvoiceModalSuccess profileCode={props.subscriber.profileCode} open={openJobSettlementFinishModal} onClose={() => setOpenJobSettlementFinishModal(false)} text={'追加決済を完了しました'} />}
      {error && <ErrorMessage open={error} onClose={() => setError(false)} text={'追加決済を完了できませんでした'} />}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default AddSettlementConfirmModal
