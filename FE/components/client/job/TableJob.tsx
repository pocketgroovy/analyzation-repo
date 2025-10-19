import moment from 'moment'
import Link from 'next/link'
import { useState } from 'react'
import { formatCurrency } from 'utils/formats'
import { getAddress, getOfferTypeLabel } from 'utils/jobConstant'
import { checkShowFieldJob, DataFieldJob } from '../../constants/dataFieldJob'
import ExtensionModal from './Modal/ExtensionModal'

const TableJob = ({ data, table, style, job, offerTypeList }: { data?: any; table: DataFieldJob; style?: any, job: any, offerTypeList: any }) => {
  const [open, setOpen] = useState(false)

  const checkShowValue = (dataField: any, show?: { key: string; value: string; not?: boolean }[]) => {
    if (show) {
      for (let i = 0; i < show.length; i++) {
        let check = false
        if (show[i].not) {
          check = show[i].value !== dataField[show[i].key]
        } else {
          check = show[i].value === dataField[show[i].key]
        }
        if (!check) return false
      }
    }
    return true
  }

  const getJobStep = (job: any) => {
    let step = 1

    if (job.jobName && job.main && job.offerType) {
      step = 2
    }

    if (
      job.workStartDatetime &&
      job.workEndDatetime &&
      job.workMeetingDatetime &&
      job.weatherCondition &&
      job.workPrefectureId &&
      job.workPlace &&
      job.castPreparation !== null &&
      job.clientPreparation !== null &&
      job.copyrightedMatterialLimit !== null &&
      job.appearanceFee !== null &&
      job.recruitmentStartDatetime &&
      job.recruitmentEndDatetime
    ) {
      if (job.castIds) {
        step = 3
      } else if (job.applicantCount !== null && job.selectionMethod && job.selectionAnnouncement) {
        step = 3
      }
    }

    return step
  }

  const editByStep = (job: any, step: number) => {
    let stepByData = getJobStep(job)
    // return stepByData < step ? goToEditStep(job, stepByData) : goToEditStep(job, step)
    return goToEditStep(job, step)
  }

  const goToEditStep = (job: any, step?: number) => {
    let link = ''
    if (job.jobType == 0) {
      link = '/client/recruitment/' + step + '/' + job.jobToken
    } else {
      link = '/client/cast-offer/' + step + '/' + job.jobToken
    }
    return link
  }

  return (
    <>
      <div className={style['recruit-offer-box']}>
        <div style={{ display: 'flex' }}>
          <h3 className={style['recruit-offer-box__h']} style={{ width: '50%' }}>
            {table.title}
          </h3>
          {data.jobStatusCode === 1 && (
            <div style={{ width: '50%', textAlign: 'end', alignItems: 'center', marginBottom: '2%' }}>
              <button className={style['recruit-offer-box-left__link']}>
                <Link href={editByStep(data, table?.step || 0)}>編集する</Link>
              </button>
            </div>
          )}
        </div>
        <ul className={style['recruit-offer-box__list']}>
          {table.children.map((field, index: number) => {
            if (!checkShowFieldJob(data, field)) return null
            let content = field?.config?.breakTag ? data[field.key]?.replace(/\n/g, '<br/>') : data[field.key]
            let iconEdit = `<a href="/client/edit" class="${style['recruit-offer-box__link']}"></a>`
            if (field?.config?.urlRedirect) {
              content = content + iconEdit
            }
            if (field?.config?.mapValue) {
              content = field?.config?.mapValue[content]
            }
            if (field?.type && field?.type === 'date') {
              content = content ? moment(content).format('YYYY/MM/DD HH:mm') : null
            }
            if (field?.type && field?.type === 'date_short') {
              content = content ? moment(content).format('YYYY/MM/DD') : null
            }
            if (field?.type && field?.type === 'currency') {
              content = formatCurrency(content)
            }
            if (field?.config?.symbol) {
              if (content !== null) {
                content = content + field?.config?.symbol
              }
            }
            if (field?.config?.offerType) {
              content = getOfferTypeLabel(content, offerTypeList)
            }
            if (field?.config?.hasAddress) {
              content = getAddress(data)
            }
            if (field?.config?.showValue) {
              const length = field?.config?.showValue.length
              let _content = ''
              for (let i = 0; i < length; i++) {
                if (checkShowValue(data, field?.config?.showValue[i].condition || field?.config?.show)) {
                  if (typeof field?.config?.showValue[i].value === 'object') {
                    const _object: any = field?.config?.showValue[i].value
                    _content = `${moment(data[_object.start]).format('YYYY/MM/DD HH:mm')}〜${moment(
                      data[_object.end]
                    ).format('YYYY/MM/DD HH:mm')}`
                  } else {
                    _content = field?.config?.showValue[i].value as string
                  }
                  break
                }
              }
              content = _content
            }
            return (
              <li className={style['recruit-offer-box__list__item']} key={index}>
                <div className={style['recruit-offer-box__th']}>{field.fieldName}
                  {!field?.config?.imageField && field?.config?.openExtensionModal && (
                    <>
                      <div className={style['pc']}>
                        <br />
                        <span style={{ fontFamily: 'HiraginoSans-W3 !important', lineHeight: '1.67', color: '#bf0000'}}>
                          選考時間は設定した日付の19時までです。<br />
                          19時を過ぎると [未判定] のキャストは自動的に [不合格] となります。<br />
                          設定した日付の19時までに全応募者の選考をお願いいたします。
                        </span>
                      </div>
                    </>
                  )}
                </div>
                {!field?.config?.imageField && !field.config?.openExtensionModal && (
                  <div className={style['recruit-offer-box__td']} dangerouslySetInnerHTML={{ __html: content }} />
                )}
                {!field?.config?.imageField && field?.config?.openExtensionModal && (
                  <div className={`${style['recruit-offer-box__td']} ${style['result']}`}>
                    {content}   19時まで
                    <div className={style['sp']}>
                        <span style={{ fontFamily: 'HiraginoSans-W3 !important', lineHeight: '1.67', color: '#bf0000'}}>
                          選考時間は設定した日付の19時までです。<br />
                          19時を過ぎると [未判定] のキャストは自動的に [不合格] となります。<br />
                          設定した日付の19時までに全応募者の選考をお願いいたします。
                        </span>
                    </div>
                    <div className={style['recruit-offer-box__td__bnr']}>
                      <a
                        onClick={() => {
                          setOpen(!open)
                        }}
                      >
                        選考結果発表日延長
                      </a>
                    </div>
                  </div>
                )}
                {field?.config?.imageField && (
                  <div className={style['recruit-offer-box__td']}>
                    <div className={style['recruit-offer-thximg']}>
                      <img src={`/uploaded/job/${data.jobToken}/${data[field.key]}`} alt="" />
                    </div>
                  </div>
                )}
              </li>
            )
          })}
        </ul>
      </div>
      <ExtensionModal data={job} open={open} onClose={() => setOpen(false)} />
    </>
  )
}

export default TableJob
