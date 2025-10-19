import { Dialog } from '@mui/material'
import _ from 'lodash'
import moment from 'moment'
import { useState } from 'react'
import 'react-datepicker/dist/react-datepicker.css'
import clientResource from 'services/clientResource'
import ErrorMessage from '~/client/error/ErrorMessage'
import LoadingWave from '~/common/Loading/LoadingWave'
import style from '../style.module.css'

export interface Props {
  open: boolean
  onClose: () => void
  data?: any
  date: any
}

const ExtensionModal = (props: Props) => {
  const [success, setSuccess] = useState(false)
  const [showLoading, setShowLoading] = useState(false)

  const dateSet = (date: any, hour: any, min: any) => {
    if (!date) return null
    return moment(Date.parse(date) + parseInt(hour, 10) * 3600000 + parseInt(min, 10) * 60000)
  }

  const dateGet = (ori: any) => {
    if (ori) {
      var dateData = new Date(ori)
      return {
        date: dateData.getFullYear() + '/' + (dateData.getMonth() + 1) + '/' + dateData.getDate(),
        hour: dateData.getHours(),
        min: dateData.getMinutes(),
      }
    }
  }
  const handleSave = async () => {
    setShowLoading(true)
    let job = _.cloneDeep(props.data)

    if (job.recruitmentStartDatetime) {
      let _recruitmentStartDatetime = dateGet(job.recruitmentStartDatetime)
      if (_recruitmentStartDatetime) {
        const recruitmentStartDate = new Date(_recruitmentStartDatetime?.date)
        const recruitmentStartTimeHour = String(_recruitmentStartDatetime.hour)
        const recruitmentStartTimeMin = String(_recruitmentStartDatetime.min)
        job.recruitmentStartDatetime = dateSet(recruitmentStartDate, recruitmentStartTimeHour, recruitmentStartTimeMin)
      }
    }
    if (job.recruitmentEndDatetime) {
      let _recruitmentEndDatetime = dateGet(job.recruitmentEndDatetime)
      if (_recruitmentEndDatetime) {
        const recruitmentEndDate = new Date(_recruitmentEndDatetime.date)
        const recruitmentEndTimeHour = String(_recruitmentEndDatetime.hour)
        const recruitmentEndTimeMin = String(_recruitmentEndDatetime.min)
        job.recruitmentEndDatetime = dateSet(recruitmentEndDate, recruitmentEndTimeHour, recruitmentEndTimeMin)
      }
    }
    if (job.workPrefectureId) {
      var prefTempInit = true
      var workPrefectureIdArr = job.workPrefectureId.split(',')
        job['workPrefectureId'+0] = parseInt(workPrefectureIdArr[0]) ? true : false
        if (prefTempInit) prefTempInit = job['workPrefectureId' + 0]
      job['workPrefectureId0'] = prefTempInit
    }

    var _workStartDatetime = dateGet(job.workStartDatetime)
    if (_workStartDatetime) {
      const workStartDate = new Date(_workStartDatetime.date)
      const workStartTimeHour = String(_workStartDatetime.hour)
      const workStartTimeMin = String(_workStartDatetime.min)
      job.workStartDatetime = dateSet(workStartDate, workStartTimeHour, workStartTimeMin)
    }

    var _workEndDatetime = dateGet(job.workEndDatetime)
    if (_workEndDatetime) {
      const workEndDate = new Date(_workEndDatetime.date)
      const workEndTimeHour = String(_workEndDatetime.hour)
      const workEndTimeMin = String(_workEndDatetime.min)
      job.workEndDatetime = dateSet(workEndDate, workEndTimeHour, workEndTimeMin)
    }

    var _workMeetingDatetime = dateGet(job.workMeetingDatetime)
    if (_workMeetingDatetime) {
      const workMeetingDate = new Date(_workMeetingDatetime.date)
      const workMeetingTimeHour = String(_workMeetingDatetime.hour)
      const workMeetingTimeMin = String(_workMeetingDatetime.min)
      job.workMeetingDatetime = dateSet(workMeetingDate, workMeetingTimeHour, workMeetingTimeMin)
    }

    if (props.date) {
      var _selectionAnnouncement = dateGet(props.date)
      if (_selectionAnnouncement) {
        const selectionAnnouncementDate = new Date(_selectionAnnouncement.date)
        job.selectionAnnouncement = dateSet(selectionAnnouncementDate, 0, 0)
      }
    }
    const result = await clientResource.extension(job, props.data.id)
    setShowLoading(false)
    if (result.status == 200) {
      setSuccess(true)
    }
  }
  return (
    <>
      <Dialog open={true} onClose={props.onClose} maxWidth="lg">
        <div className={style['block']}>
          <button id="close" style={{ display: 'none' }}></button>
          <div className={style['modal-header']} style={{ fontSize: '16px', padding: '24px' }}>
            選考結果発表日延長
          </div>
          <div style={{ padding: '20px' }}>
            <p style={{ marginTop: '5px', fontSize: '12px' }}>選考結果発表日を延長します。よろしいですか?</p>
          </div>
          <div className={style['modal-footer']}>
            <div className={style['increase-btn']}>
              <a
              className={style['extension-yes']}
                onClick={handleSave}
                style={{
                  padding: '10px 20px',
                  borderRadius: '4px',
                  fontSize: '14px',
                  color: '#fff',
                  backgroundColor: '#56b8b8',
                  cursor: 'pointer',
                }}
              >
                はい
              </a>
              <a
                className={[style['increase-btn__cancel'], style['extension']].join(' ')}
                style={{ padding: '10px 20px', borderRadius: '4px', fontSize: '14px', marginLeft: '5px' }}
                onClick={props.onClose}
              >
                いいえ
              </a>
            </div>
          </div>
        </div>
      </Dialog>
      {success && (
        <ErrorMessage open={success} onClose={() => setSuccess(false)} text={'選考結果発表日が延長されました'} />
      )}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default ExtensionModal
