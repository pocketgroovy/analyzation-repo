import style from './RecommendModal.module.css'
import LoadingModal from '~/common/Loading/LoadingModal'
import { Dialog } from '@mui/material'
import ConfirmModal from './ConfirmModal'
import { useEffect, useState } from 'react'
import SuccessModal from './SuccessModal'
import clientResource from 'services/clientResource'

export interface Props {
  modelId: any
  jobId: any
  onClose: () => void
}

export type proposalType = {
  reason: any
  detail: string
}

const RecommendModal = (props: Props) => {
  const defaultDetail =
    'ご提案ありがとうございました。\n検討させていただきました結果、今回についてはご提案を見送らせていただく運びとなりました。\nまた機会ございましたらよろしくお願いいたします。'
  const [proposal, setProposal] = useState<proposalType>({ reason: '0', detail: defaultDetail })
  const [showConfirm, setShowConfirm] = useState(false)
  const [showSuccess, setShowSuccess] = useState(false)
  const [showDialog, setShowDialog] = useState(true)
  const [showLoading, setShowLoading] = useState(false)
  const [windowSize, setWindowSize] = useState(1024)

  const handleClickSave = () => {
    setShowConfirm(true)
  }

  const handleCancelConfirm = () => {
    setShowConfirm(false)
    setShowDialog(true)
  }

  const handleConfirm = async () => {
    setShowLoading(true)
    const res = await clientResource.postProposal(props.jobId, props.modelId, proposal.reason, proposal.detail.trim())
    setShowLoading(false)
    setShowConfirm(false)
    setShowSuccess(true)
  }

  const handleCloseModal = () => {
    setShowSuccess(false)
    setShowConfirm(false)
    setShowLoading(true)
    localStorage.setItem('recommendCastId', props.modelId)
    location.reload()
  }

  const handleReasonChange = (event: any) => {
    const selectedValue = event.target.value
    setProposal({ ...proposal, reason: selectedValue })
  }

  const handleDetailChange = (event: any) => {
    const detail = event.target.value
    if (detail.length <= 1000) {
      setProposal({ ...proposal, detail: detail })
    }
  }

  useEffect(() => {
    const handleSize = () => {
      setWindowSize(window.innerWidth)
    }
    handleSize()
    window.addEventListener('resize', handleSize)
    return () => {
      window.removeEventListener('resize', handleSize)
    }
  }, [])

  return (
    <>
      {showSuccess && <SuccessModal onClose={handleCloseModal} />}
      {showConfirm && <ConfirmModal onClose={handleCancelConfirm} handleConfirm={handleConfirm} />}
      <Dialog
        PaperProps={{
          style: {
            borderRadius: '5px',
            padding: '0',
            boxShadow: '0 5px 15px 0 rgba(0, 0, 0, 0.5) !important',
            width: `${windowSize > 768 ? '800px' : '95vw'}`,
          },
        }}
        sx={{
          '& .MuiDialog-paper': {
            margin: `${windowSize > 768 ? 'auto !important' : '12px auto 0px !important'}`,
          },
        }}
        open={true}
        onClose={props.onClose}
        maxWidth="xl"
        className={style['custom-dialog']}
      >
        <div className={style['block']} style={{ display: showDialog ? 'block' : 'none' }}>
          <div className={style['header']}>提案を見送る</div>
          <div className={style['body']}>
            <div className={style['title']}> 提案を見送ります。</div>
            <div className={style['line-1']}>
              <div className={style['title-1']}>提案の見送り理由を選択してください</div>
              {proposal.reason == '0' && <div className={style['required']}>必須</div>}
            </div>
            <select
              name="recommend"
              className={style['select']}
              id="selectOption"
              value={proposal.reason}
              onChange={handleReasonChange}
            >
              <option className={style['option-1']} value="0">
                -- 選択してください --
              </option>
              <option value="1">予算が合わない</option>
              <option value="2">期間が合わない</option>
              <option value="3">イメージが合わない</option>
              <option value="4">その他</option>
            </select>
            <div className={style['line-2']}>
              <div className={style['title-1']}>詳細な理由を入力してください</div>
              <div className={style['confirm']}>任意</div>
            </div>
            <textarea className={style['text-area']} value={proposal.detail} onChange={handleDetailChange}></textarea>
          </div>
          <div className={style['footer']}>
            <div className={style['button-1']} onClick={props.onClose}>
              キャンセル
            </div>
            <div
              className={`${style['button-2']} ${proposal.reason == '0' ? style['inactive'] : ''}`}
              onClick={handleClickSave}
            >
              送信
            </div>
          </div>
        </div>
      </Dialog>
      {showLoading && <LoadingModal />}
    </>
  )
}

export default RecommendModal
