import { Dialog } from '@mui/material'
import { useEffect, useState } from 'react'
import clientResource from 'services/clientResource'
import { formatCurrency } from 'utils/formats'
import InvoiceModalSuccess from '~/client/error/InvoiceModalSuccess'
import LoadingWave from '~/common/Loading/LoadingWave'
import style from './style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  subscriber?: any
  job?: any
  messageId?: any
  messageTime?: any
}

const AddInvoiceDetailModal = (props: Props) => {
  const [settlement, setSettlement] = useState<any>()
  const [success, setSuccess] = useState(false)
  const [showLoading, setShowLoading] = useState(false)

  const fetchSettlement = async () => {
    if (props.job.jobType == 0) {
      const result = await clientResource.getUpdateCaluculateJob(props.subscriber.id, props.messageId)
      setSettlement(result?.data)
    } else {
      const result = await clientResource.getUpdateCaluculateOffer(props.subscriber.id, props.messageId)
      setSettlement(result?.data)
    }
    
  }

  const passConfirm = async () => {
    setShowLoading(true)
    const credit = {
      token: null,
      creditCompanyName: 'INVOICE',
    }
    const result = await clientResource.updatePayment(credit, props.messageId)
    setShowLoading(false)
    if (result.status == 200) {
      setSuccess(true)
      window.location.reload()
    }
  }

  useEffect(() => {
    fetchSettlement()
  }, [])
  return (
    <>
      <Dialog open={props.open} onClose={props.onClose} maxWidth={'md'}>
        <div className={style['block']}>
          <div className={style['modal-header']} style={{ display: 'flex', alignItems: 'center', padding: '5px 24px' }}>
            <div
              className={style['modal-header__h']}
              style={{ fontSize: '20px', color: '#d81422', fontWeight: 'bold', marginRight: '50px' }}
            >
              増額決済内容を確認
            </div>
            <div className={style['modal-header__text']} style={{ fontSize: '12px', lineHeight: 1.25 }}>
              <span className={style['modal-header__text__red']} style={{ color: '#d81422' }}>
                ＜注意＞
              </span>
              <br />
              オファー時に設定いただいた「報酬」は既にご決済されています。
              <br />
              <span className={style['modal-header__text__red']} style={{ color: '#d81422' }}>
                増額分のみのご決済となります。
              </span>
              <br />
              内容をご確認いただきご決済ください。
            </div>
          </div>
          <section className={style['modal-body form']} style={{ marginBottom: 0, padding: '10px 30px 0' }}>
            <div className={style['settlement-modal-top-wrap']} style={{borderBottom: '1px dashed #eaeaea'}}>
              <div className={style['title']} style={{fontSize: '14px', color: '#333', fontWeight: 'bold', wordBreak: 'break-all'}}>
                {props.job.jobName} 
              </div>
              <div className={style['id']} style={{marginTop: '10px', paddingBottom: '15px'}}>
                <span style={{fontSize: '12px', color: '#999999', fontWeight: 'normal'}}>案件ID：</span>
                <span style={{fontSize: '12px', color: '#333', fontWeight: 'bold'}}>{props.job.jobToken}</span>
              </div>
            </div>

            <div className={[style['settlement-modal-cast-data'], style['no-cast-img']].join(' ')}>
              <div className={style['data']}>
                <div className={style['name']} style={{padding: '7px 0px'}}>
                  <span style={{fontSize: '12px', color: '#999999', fontWeight: 'normal'}}>キャスト名：</span>
                  <span style={{fontSize: '12px', color: '#333', fontWeight: 'bold'}}>{props.subscriber.nickname}</span>
                </div>
                <div className={style['code']}>
                  <span style={{fontSize: '12px', color: '#999999', fontWeight: 'normal'}}>プロフィールコード：</span>
                  <span style={{fontSize: '12px', color: '#333', fontWeight: 'bold'}}>{props.subscriber.profileCode}</span>
                </div>
              </div>
            </div>

            <table className={style['table-modal-increase']} style={{ border: '2px solid #d81422', margin: '5px 0' }}>
              <tr style={{ fontSize: '15px' }}>
                <th style={{ fontWeight: 'bold', padding: '10px 40px 0px 10px' }}>
                  増額報酬
                  {settlement?.increaseType == 2 && '（税込）'}  
                </th>
                <td style={{ fontWeight: 'normal', padding: '10px 10px 0px 0px' }}>
                  {formatCurrency(settlement?.remuneration || 0)} 円
                </td>
              </tr>
              <tr style={{ fontSize: '15px' }}>
                <th style={{ fontWeight: 'bold', padding: '2px 40px 10px 10px', textAlign: 'left' }}>増額条件</th>
                <td
                  style={{
                    whiteSpace: 'pre-wrap',
                    textAlign: 'left',
                    fontWeight: 'normal',
                    padding: '2px 10px 10px 0px',
                  }}
                >
                  {settlement?.increaseCondition}
                </td>
              </tr>
            </table>
            <table className={style['table-modal-increase']} style={{ marginBottom: '10px' }}>
              <tr style={{ display: 'flex', justifyContent: 'space-between', width: '210px' }}>
                <th style={{fontWeight: 'bold'}}>
                  システム利用料
                  {settlement?.increaseType == 2 && '（税込）'}  
                  <a
                    href="https://guide.cloudcasting.jp/charge/"
                    rel="noreferrer"
                    className={style['icon-link']}
                    target="_blank"
                  >
                    <span className={style['icon-quest']}></span>
                  </a>
                </th>
                <td style={{fontWeight: 'normal'}}>
                  {formatCurrency(
                    settlement?.matchingCommissionCost * (settlement?.count - settlement?.matchingCommissionFreeCount) +
                      settlement?.overMatchingCommissionCost || 0
                  )}{' '}
                  円
                </td>
              </tr>
              {settlement?.increaseType != 2 && 
                (<tr style={{ display: 'flex', justifyContent: 'space-between', width: '210px' }}>
                  <th style={{fontWeight: 'bold'}}>消費税</th>
                  <td style={{fontWeight: 'normal'}}>{formatCurrency(settlement?.consumptionTaxCost || 0)} 円</td>
                </tr>)
              }
              <tr style={{ display: 'flex', justifyContent: 'space-between', width: '210px' }}>
                {settlement?.increaseType != 2 && <th className={style['th-goukei']} style={{fontWeight: 'bold'}}>合計（税込）</th>}
                {settlement?.increaseType == 2 && <th className={style['th-goukei']} style={{fontWeight: 'bold'}}>合計</th>}
                <td className={style['td-goukei']} style={{fontWeight: 'normal'}}>{formatCurrency(settlement?.invoiceAmount || 0)} 円</td>
              </tr>
            </table>

            <table className={style['table-modal-increase']} style={{ fontWeight: 'normal' }}>
              <tr>
                <th >お支払い方法</th>
                <td>銀行振込（請求書発行）</td>
              </tr>
              <tr>
                <th>お支払い期限</th>
                <td>決済日の翌月末日（金融機関休業日の場合は前営業日）</td>
              </tr>
            </table>

            <div style={{ marginBottom: '20px', fontSize: '12px' }}>
              <p style={{ margin: '0 0 10px 0' }}>
                法人の方は、お支払い手続きに「請求書発行（月末締め翌月未払い）」と「カード決済」をご利用いただけます。
              </p>
              <p style={{ margin: '0 0 10px 0' }}>ご希望に応じて、アカウント情報編集から決済方法を選択してください。</p>
              <p style={{ margin: 0 }}>
                <a href="https://cloudcasting.jp/client/edit" style={{ color: ' #32bbb7' }}>
                  アカウント情報を編集する＞＞
                </a>
              </p>
            </div>
          </section>

          <div className={style['modal-footer']}>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <div style={{ marginLeft: 'auto' }} className={style['modal-footer__btn']}>
                <a
                  className={style['btn']}
                  href="/contact/"
                  style={{ fontSize: '13px', padding: '4px 20px', lineHeight: '1.25', height: '40px' }}
                >
                  金額の訂正は
                  <br />
                  事務局へお問い合わせください
                </a>
                <a className={[style['btn'], style['btn-pink']].join(' ')} onClick={passConfirm}>
                  この内容で決済する
                </a>
                <a className={[style['btn'], style['btn-white']].join(' ')} onClick={props.onClose}>
                  戻る
                </a>
              </div>
            </div>
          </div>
        </div>
      </Dialog>
      {success && <InvoiceModalSuccess profileCode={props.subscriber.profileCode} open={success} onClose={() => setSuccess(false)} text={'追加決済を完了しました'} />}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default AddInvoiceDetailModal
