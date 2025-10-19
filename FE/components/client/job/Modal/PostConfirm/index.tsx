import TodayIcon from '@mui/icons-material/Today'
import { Dialog } from '@mui/material'
import { makeStyles } from '@material-ui/core/styles';
import ja from 'date-fns/locale/ja'
import _ from 'lodash'
import moment from 'moment'
import { useState } from 'react'
import DatePicker from 'react-datepicker'
import 'react-datepicker/dist/react-datepicker.css'
import style from './style.module.css'
import FinishModal from './FinishModal'
import snsPostResource from 'services/snsPostResource'
import { formatShortDate } from 'utils/formats'
import ConfirmModal from "../MessageModal/ConfirmModal";

export interface Props {
  profileCode: string
  detailPost: any
  onClose: () => void
  statusReply: number
}

const useStyles = makeStyles({
  customPaper: {
    overflowY: 'unset'
  },
});

const PostConfirm = (props: Props) => {
  const [showModalFinish, setShowModalFinish] = useState(false)
  const [startDate, setStartDate] = useState<any>()
  const [endDate, setEndDate] = useState<any>()
  const _hour = Array.from({ length: 24 }, (_, i) => String(i).padStart(2, '0'))
  const _minute = Array.from({ length: 12 }, (_, i) => String(i * 5).padStart(2, '0'))
  const [startHour, setStartHour] = useState(_hour[0])
  const [endHour, setEndHour] = useState(_hour[0])
  const [startMinute, setStartMinute] = useState(_minute[0])
  const [endMinute, setEndMinute] = useState(_minute[0])
  const [isOpen, setIsOpen] = useState(true)
  const [editRequest, setEditRequest] = useState()
  const [dataInputStart, setDataInputStart] = useState(() => {
    if (startDate) return moment(startDate).format('YYYY/MM/DD')
    return ''
  })
  const [dataInputEnd, setDataInputEnd] = useState(() => {
    if (endDate) return moment(endDate).format('YYYY/MM/DD')
    return ''
  })
  const [showModalConfirm, setShowModalConfirm] = useState(false)

  const checkFormatDate = (value: string) => {
    return /^((19\d{2})|2\d{3})\/((0[13578]|1[02])(?=\/(0[1-9]|[12][0-9]|3[01]))|(0[469]|11)(?=\/(0[1-9]|[12][0-9]|30))|(02)(?=\/(0[1-9]|[12][0-9])))\/(0[1-9]|[12][0-9]|3[01])$/.test(
      value
    )
  }

  const handleChangeDate = (e: any) => {
    const value = e.target.value
    if (e.target.value == '') {
      setStartDate(new Date())
    }
    setDataInputStart(value)
    if (checkFormatDate(value)) {
      const date = new Date(value.replace(/\//g, '-'))
      setStartDate(date)
    }
  }

  const handleChangeDateEnd = (e: any) => {
    const value = e.target.value
    if (e.target.value == '') {
      setEndDate(new Date())
    }
    setDataInputEnd(value)
    if (checkFormatDate(value)) {
      const date = new Date(value.replace(/\//g, '-'))
      setEndDate(date)
    }
  }

  const DatepickerInput = ({ ...props }) => <input type="text" {...props} readOnly />
  const closeCalendar = () => {
    setIsOpen(false)
    setTimeout(() => setIsOpen(true), 10)
  }

  const handleChangeRequestEdit = (e: any) => {
    let value = e.target.value
    if (value[value.length - 1] === ' ' && value[value.length - 2] === ' ') {
      value = value.trim()
    }
    setEditRequest(value)
  }

  const handleConfirm = (e: any) => {
    setShowModalConfirm(true)
  }

  const handleSubmitResponse = async () => {
    let url = ''
    const data = {
      draftId: props.detailPost.snsPostDraftId,
      contentEditRequest: editRequest,
      requestStartTime: `${moment(startDate).format('YYYY-MM-DD')} ${startHour}:${startMinute}:00`,
      requestEndTime: `${moment(endDate).format('YYYY-MM-DD')} ${endHour}:${endMinute}:00`,
    }
    if (props.statusReply == 3) {
      url = '/sns-post-draft/api/client-response/resubmit'
    } else if (props.statusReply == 4) {
      url = '/sns-post-draft/api/client-response/no-resubmit'
    } else {
      url = '/sns-post-draft/api/client-response/not-fix'
      delete data.contentEditRequest
    }
    const result = await snsPostResource.clientResponse(data, url)
    if (result?.status == 200) {
      setShowModalFinish(true)
    }
  }

  const checkDisabled = () => {
    if (
      !checkFormatDate(dataInputStart) ||
      !checkFormatDate(dataInputEnd) ||
      !startDate ||
      !endDate ||
      !startHour ||
      !startMinute ||
      !endHour ||
      !endMinute ||
      !dataInputStart ||
      !dataInputEnd ||
      checkDateAfter(dataInputStart) ||
      checkDateAfter(dataInputEnd) ||
      (props.statusReply !== 2 && (!editRequest || editRequest == ' ')) ||
      formatShortDate(startDate) > formatShortDate(endDate) ||
      (formatShortDate(startDate) == formatShortDate(endDate) && parseInt(startHour) > parseInt(endHour)) ||
      (formatShortDate(startDate) == formatShortDate(endDate) &&
        parseInt(startHour) == parseInt(endHour) &&
        parseInt(startMinute) > parseInt(endMinute))
    ) {
      return true
    }
    return false
  }

  const checkDateAfter = (value: string) => {
    if (checkFormatDate(value)) {
      const now = moment(new Date()).format('YYYY/MM/DD');
      if (value >= now){
        return false;
      } 
      return true;
    }
   return false;
  };
  const classes = useStyles();
  return (
    <>
      <Dialog open={true} classes={{ paper: classes.customPaper }} onClose={props.onClose} maxWidth="lg" style={{overflowY: 'auto'}}>
        <div className={style['container']} style={{overflowY: 'unset'}}>
          <div className={style['header']}>クライアント確認</div>
          <div className={style['body']}>
            <div>
              {props.statusReply == 2 && <span className={style['reply-status']}>修正なし（確認完了）</span>}
              {props.statusReply == 3 && <span className={style['reply-status']}>修正依頼（再提出）</span>}
              {props.statusReply == 4 && <span className={style['reply-status']}>修正依頼（再提出不要）</span>}
            </div>
            {(props.statusReply == 3 || props.statusReply == 4) && (
              <>
                <div className={style['reply-request']}>修正依頼内容</div>
                <textarea
                  className={style['text-area']}
                  onChange={handleChangeRequestEdit}
                  placeholder="〇〇を〇〇に変更してください。&#13;&#10;
                   #〇〇を消してください。"
                ></textarea>
              </>
            )}
            {props.statusReply == 3 && <div className={style['resubmit-time']}>再提出期日</div>}
            {(props.statusReply == 4 || props.statusReply == 2) && (
              <div className={style['resubmit-time']}>投稿期日</div>
            )}
            <div className={style['setting-time_area']}>
              <p className={style['offer-modal__calendar']}>
                <input value={dataInputStart} onChange={handleChangeDate} className={style['input-time']} />

                <div className={style['icon-calendar']}>
                  {isOpen && (
                    <DatePicker
                      onClickOutside={() => {}}
                      className={style['input-date']}
                      dropdownMode={'select'}
                      showDisabledMonthNavigation
                      minDate={new Date()}
                      selected={startDate ? startDate : new Date()}
                      onChange={(date: Date) => {
                        setStartDate(date)
                        setDataInputStart(moment(date).format('YYYY/MM/DD'))
                      }}
                      locale={ja}
                      customInput={<DatepickerInput />}
                    >
                      <div style={{ padding: '10px 9px 2px' }}>
                        <button
                          className={`${style['btn']} ${style['btn-today']}`}
                          onClick={() => {
                            closeCalendar()
                            setStartDate(new Date())
                            setDataInputStart(moment(new Date()).format('YYYY/MM/DD'))
                          }}
                        >
                          今日
                        </button>
                        <button
                          className={`${style['btn']} ${style['btn-clear']}`}
                          onClick={() => {
                            setDataInputStart('')
                            closeCalendar()
                          }}
                        >
                          クリア
                        </button>
                        <button
                          className={`${style['btn']} ${style['btn-close']}`}
                          onClick={() => {
                            closeCalendar()
                          }}
                        >
                          閉じる
                        </button>
                      </div>
                    </DatePicker>
                  )}
                  <div style={{ position: 'absolute', top: '53%', left: '50%', transform: 'translate(-50%, -50%)' }}>
                    <TodayIcon />
                  </div>
                </div>
              </p>
              <div className={style['setting-time']}>
                <select value={startHour} name="_hour" required onChange={(e: any) => setStartHour(e.target.value)}>
                  {Object.keys(_hour).map((value: any) => (
                    <option key={value} value={_hour[value]}>
                      {_hour[value]}
                    </option>
                  ))}
                </select>
              </div>{' '}
              ：
              <div className={style['setting-time']}>
                <select
                  value={startMinute}
                  name="_minute"
                  required
                  onChange={(e: any) => setStartMinute(e.target.value)}
                >
                  {Object.keys(_minute).map((value: any) => (
                    <option key={value} value={_minute[value]}>
                      {_minute[value]}
                    </option>
                  ))}
                </select>
              </div>
              <div className={style['text-note']}>から</div>
            </div>
            <div className={style['setting-time_area']}>
              <p className={style['offer-modal__calendar']}>
                <input value={dataInputEnd} onChange={handleChangeDateEnd} className={style['input-time']} />

                <div className={style['icon-calendar']}>
                  {isOpen && (
                    <DatePicker
                      onClickOutside={() => {}}
                      className={style['input-date']}
                      dropdownMode={'select'}
                      showDisabledMonthNavigation
                      minDate={new Date()}
                      selected={endDate ? endDate : new Date()}
                      onChange={(date: Date) => {
                        setEndDate(date)
                        setDataInputEnd(moment(date).format('YYYY/MM/DD'))
                      }}
                      locale={ja}
                      customInput={<DatepickerInput />}
                    >
                      <div style={{ padding: '10px 9px 2px' }}>
                        <button
                          className={`${style['btn']} ${style['btn-today']}`}
                          onClick={() => {
                            closeCalendar()
                            setEndDate(new Date())
                            setDataInputEnd(moment(new Date()).format('YYYY/MM/DD'))
                          }}
                        >
                          今日
                        </button>
                        <button
                          className={`${style['btn']} ${style['btn-clear']}`}
                          onClick={() => {
                            setDataInputEnd('')
                            closeCalendar()
                          }}
                        >
                          クリア
                        </button>
                        <button
                          className={`${style['btn']} ${style['btn-close']}`}
                          onClick={() => {
                            closeCalendar()
                          }}
                        >
                          閉じる
                        </button>
                      </div>
                    </DatePicker>
                  )}
                  <div style={{ position: 'absolute', top: '53%', left: '50%', transform: 'translate(-50%, -50%)' }}>
                    <TodayIcon />
                  </div>
                </div>
              </p>
              <div className={style['setting-time']}>
                <select value={endHour} name="_hour" required onChange={(e: any) => setEndHour(e.target.value)}>
                  {Object.keys(_hour).map((value: any) => (
                    <option key={value} value={_hour[value]}>
                      {_hour[value]}
                    </option>
                  ))}
                </select>
              </div>{' '}
              ：
              <div className={style['setting-time']}>
                <select value={endMinute} name="_minute" required onChange={(e: any) => setEndMinute(e.target.value)}>
                  {Object.keys(_minute).map((value: any) => (
                    <option key={value} value={_minute[value]}>
                      {_minute[value]}
                    </option>
                  ))}
                </select>
              </div>
              <div className={style['text-note']}>まで</div>
            </div>
            {props.statusReply == 3 && <div className={style['note']}>※提出期日を選択してください。</div>}
            {(props.statusReply == 4 || props.statusReply == 2) && (
              <div className={style['note']}>※投稿期日を選択してください。</div>
            )}
          </div>
          <div className={style['footer']}>
            <div className={style['btn-cancle']} onClick={props.onClose}>
              キャンセル
            </div>
            <div
              className={[style['btn-submit'], checkDisabled() ? style['disabled'] : ''].join(' ')}
              onClick={handleConfirm}
            >
              送信
            </div>
          </div>
        </div>
      </Dialog>
      {showModalConfirm && <ConfirmModal onClose={() => setShowModalConfirm(false)} onConfirm={handleSubmitResponse} />}
      {showModalFinish && <FinishModal onClose={() => setShowModalFinish(false)} profileCode={props.profileCode} />}
    </>
  )
}

export default PostConfirm
