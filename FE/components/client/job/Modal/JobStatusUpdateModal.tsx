import { Dialog } from '@mui/material'
import { useState } from 'react'
import clientResource from 'services/clientResource'
import ErrorMessage from '~/client/error/ErrorMessage'
import LoadingWave from '~/common/Loading/LoadingWave'
import style from './style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
  status: any
  jobType: number
  isList : boolean
}

const JobStatusUpdateModal = (props: Props) => {
  const [success, setSuccess] = useState(false)
  const [showLoading, setShowLoading] = useState(false)
  
  if (props.data != null) props.data.jobType = props.jobType

  const updateStatus = async () => {
    setShowLoading(true)
    var data =  props.data;
    if(props.isList){
      let result = await clientResource.updateStatusListJob(props.data.id, data)
      setShowLoading(false)
      if (result.status == 200) {
        setSuccess(true)
      }
    } else {
      if (props.jobType == 0) {

        data.subscriberStatus = props.status;

        let result = await clientResource.updateStatusJob(props.data.id, data)
        setShowLoading(false)
        if (result.status == 200) {
          setSuccess(true)
        }
      } else {
        let result = await clientResource.changeOfferStatus(props.data.id)
        setShowLoading(false)
        if (result.status == 200) {
          setSuccess(true)
        }
      }
    }
    
  }
  return (
    <>
      <Dialog open={props.open} onClose={props.onClose}>
        <div className={style['messages-status-change']}>
          <h2 className={style['messages-status-change__h']}>ステータス変更</h2>
          <div className={style['messages-status-change__box']}>
            {props.status == 2 && (
              <p className={style['messages-status-change__text']}>
                <span className={style['messages-status-change__text__bold']}>合格候補に変更します。</span>
                <br />
                <br />
                <p className={style['messages-status-change__text__left']}>◆「合格候補」に変更後は速やかにご決済にお進みください。</p>
                <p className={style['messages-status-change__text__left']}>◆ご決済後に起用確定（個別契約の締結）となります。</p>
                <p className={style['messages-status-change__text__red']}>※「合格候補」に変更後はステータス変更はできませんのでご注意ください。</p>
              </p>
            )}
            {props.status == 3 && (
              <p className={style['messages-status-change__text']}>
                <span className={style['messages-status-change__text__bold']}>検討中に変更します。</span>
                <br />
                <br />
                <p className={style['messages-status-change__text__left']}>◆キャストとのフリーメッセージでのやりとりが可能になります。</p>
                <p className={style['messages-status-change__text__left']}>◆14日後に自動的に「不採用」となりますので、お早めに最終選考をお願いいたします。</p>
                <p className={style['messages-status-change__text__left']}>◆起用確定の場合は「合格候補」に変更しご決済をお願いいたします。</p>
                <p className={style['messages-status-change__text__red']}>※メールやDMなどの個人情報でやり取りは利用規約に基づき禁止されております。</p>
              </p>
            )}
            {props.status == 4 && props.jobType == 0 && (
              <p className={style['messages-status-change__text']}>
                <span style={{ fontWeight: 'bold' }}>不採用に変更します。</span>
                <br />
                <br />
                <span>◆不採用にするとキャストとのメッセージができなくなり、応募詳細が閲覧できなくなります。</span><br />
                <span style={{ color: 'red' }}>※間違って不採用に変更してしまったなどの場合は、事務局までお問い合わせください。</span>
              </p>
            )}
            {props.status == 4 && props.jobType == 1 && (
              <p
                className={style['messages-status-change__text']}
                style={{ color: '#333333', lineHeight: '1.54', fontSize: '13px', paddingBottom: '91px' }}
              >
                <span style={{ fontWeight: 'bold' }}>不成立に変更します。</span>
                <br />
                <br />
                <span>◆不成立にするとキャストとのメッセージができなくなり、応募詳細が閲覧できなくなります。</span><br />
                <span style={{ color: 'red' }}>※間違って不成立に変更してしまったなどの場合は、事務局までお問い合わせください。</span>
              </p>
            )}
            <div className={style['messages-status-change__bnr']}>
              <a className={style['messages-status-change__bnr__cancel']} onClick={props.onClose}>
                キャンセル
              </a>
              {props.data && (
                <a className={style['messages-status-change__bnr__submit']} onClick={() => updateStatus()}>
                  変更する
                </a>
              )}
            </div>
          </div>
        </div>
      </Dialog>
      {success && <ErrorMessage open={success} onClose={() => location.reload()} text={'ステータスを登録しました'} />}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default JobStatusUpdateModal
