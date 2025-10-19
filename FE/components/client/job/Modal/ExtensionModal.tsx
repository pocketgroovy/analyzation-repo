import CloudUploadIcon from '@mui/icons-material/CloudUpload';
import TodayIcon from '@mui/icons-material/Today';
import { Dialog } from '@mui/material';
import Button from '@mui/material/Button';
import { styled } from '@mui/material/styles';
import ja from 'date-fns/locale/ja';
import moment from 'moment';
import { useEffect, useState } from 'react';
import DatePicker from 'react-datepicker';
import 'react-datepicker/dist/react-datepicker.css';
import style from '../style.module.css';
import ExtensionConfirm from './ExtensionConfirm';
import { red } from '@mui/material/colors';

export interface Props {
  open: boolean;
  onClose: () => void;
  data?: any;
}

const ButtonModal = styled(Button)({
  fontSize: 14,
  border: 'none',
  backgroundColor: '#32bbb7',
  padding: '10px 20px',
  marginRight: '7px',
  color: 'white',
  '&:hover': {
    border: 'none',
    color: '#333',
    backgroundColor: '#32bbb7',
  },
  ':disabled': {
    color: '#fff',
    opacity: 0.8,
    border: 'none'
  }
});

const ExtensionModal = (props: Props) => {
  const [startDate, setStartDate] = useState(props.data.selectionAnnouncement || '');
  const [isOpen, setIsOpen] = useState(true);
  const [isErrorAnnouncementDate1, setErrorAnnouncementDate1] = useState(true);
  const [isErrorAnnouncementDate2, setErrorAnnouncementDate2] = useState(true);
  const [showConfirm, setShowConfirm] = useState(false)
  const [dataInput, setDataInput] = useState(() => {
    if (startDate) return moment(startDate).format('YYYY/MM/DD')
    return ''
  });
  const minDate = new Date (props.data.recruitmentEndDatetime);
  const maxDate = new Date (props.data.workStartDatetime);
  maxDate.setDate(maxDate.getDate() -1);
  const checkFormatDate = (value: string) => {
    return /^((19\d{2})|2\d{3})\/((0[13578]|1[02])(?=\/(0[1-9]|[12][0-9]|3[01]))|(0[469]|11)(?=\/(0[1-9]|[12][0-9]|30))|(02)(?=\/(0[1-9]|[12][0-9])))\/(0[1-9]|[12][0-9]|3[01])$/.test(
      value
    );
  };
  const checkAnnounceDateAfterWorkStartDate = (value: string) => {
    if (moment(value).format('YYYY/MM/DD') >= moment(props.data.workStartDatetime).format('YYYY/MM/DD')) {
      return false
    } else return true
  }
  const checkAnnounceDateBeforeRecruitmentEndDate = (value: string) => {
    var tempDate = new Date(props.data.recruitmentEndDatetime);
    tempDate.setHours(0);
    tempDate.setMinutes(0);
    if (new Date(value) < tempDate) {
      return false
    } else return true
  }
  const handleChangeDate = (e: any) => {
    const value = e.target.value;
    if (moment(value).format('YYYY/MM/DD') >= moment(props.data.workStartDatetime).format('YYYY/MM/DD')) {
      setErrorAnnouncementDate1(false)
    } else {
      setErrorAnnouncementDate1(true)
    }
    var tempDate = new Date(props.data.recruitmentEndDatetime);
    tempDate.setHours(0);
    tempDate.setMinutes(0);
    if (new Date(value) < tempDate) {
      setErrorAnnouncementDate2(false)
    } else {
      setErrorAnnouncementDate2(true)
    }

    if (e.target.value == '') {
      setStartDate(new Date())
    }
    setDataInput(value);
    if (checkFormatDate(value)) {
      const date = new Date(value.replace(/\//g, '-'));
      setStartDate(date);
    }
  };

  const DatepickerInput = ({ ...props }) => (
    <input type="text" {...props} readOnly />
  );

  const checkDateAfter = (value: string) => {
    if (value == moment(props.data.selectionAnnouncement).format('YYYY/MM/DD')) return false
    if (checkFormatDate(value)) {
      const now = moment(new Date()).format('YYYY/MM/DD');
      if (value >= now) {
        return false;
      }
      return true;
    }
    return false;
  };

  const handleShowPopUp = () => {
    setShowConfirm(true)
  }

  const closeCalendar = () => {
    setIsOpen(false);
    setTimeout(() => setIsOpen(true), 10);
  };

  useEffect(() => {
    setDataInput(moment(props.data.selectionAnnouncement).format('YYYY/MM/DD'));
    setStartDate(new Date(props.data.selectionAnnouncement));
    if (moment(props.data.selectionAnnouncement).format('YYYY/MM/DD') >= moment(props.data.workStartDatetime).format('YYYY/MM/DD')) {
      setErrorAnnouncementDate1(false)
    } else {
      setErrorAnnouncementDate1(true)
    }
    var tempDate = new Date(props.data.recruitmentEndDatetime);
    tempDate.setHours(0);
    tempDate.setMinutes(0);
    if (new Date(props.data.selectionAnnouncement) < tempDate) {
      setErrorAnnouncementDate2(false)
    } else {
      setErrorAnnouncementDate2(true)
    }
  }, [props.open])
  return (
    <>
      <Dialog open={props.open} onClose={props.onClose} style={{ maxWidth: 'auto' }}>
        <div className={style['block']} style={{ width: '638px', backgroundColor: 'white', overflowY: 'scroll' }}>
          <button id="close" style={{ display: 'none' }}></button>
          <div className={style['modal-header']} style={{ fontWeight: 'bold' }}>選考結果発表日延長</div>
          <div className={style['lead-block']}>
            <p style={{ marginTop: '5px', fontSize: '12px' }}>
              選考結果発表日を延長します。選考結果発表日を選んで下さい。
            </p>
          </div>
          <section className={`${style['modal-body']} ${style['form']}`}>
            <div className={style['offer-modal']}>
              <div className={style['offer-modal__col1']}>
                選考結果発表日
                {!dataInput && <span className={style['inputRequired']}>（必須）</span>}
                {checkDateAfter(dataInput) && (
                  <span
                    className={style['inputRequired']}
                  >
                    （過去の日付エラー）
                  </span>
                )}
              </div>
              <div className={style['offer-modal__col2']}>
                <p className={style['offer-modal__calendar']}>
                  <input value={dataInput} onChange={handleChangeDate} className={style['input-time']} />

                  <div className={style['icon-calendar']}>
                    {isOpen && (
                      <DatePicker
                        onClickOutside={() => {
                        }}
                        className={style['input-date']}
                        dropdownMode={'select'}
                        showDisabledMonthNavigation
                        minDate={minDate}
                        maxDate={maxDate}
                        selected={startDate ? startDate : new Date()}
                        onChange={(date: Date) => {
                          setStartDate(date);
                          if (moment(date).format('YYYY/MM/DD') >= moment(props.data.workStartDatetime).format('YYYY/MM/DD')) {
                            setErrorAnnouncementDate1(false)
                          } else {
                            setErrorAnnouncementDate1(true)
                          }
                          
                          var tempDate = new Date(props.data.recruitmentEndDatetime)
                          tempDate.setHours(0);
                          tempDate.setMinutes(0);
                          if (new Date(date) < tempDate) {
                            setErrorAnnouncementDate2(false)
                          } else {
                            setErrorAnnouncementDate2(true)
                          }

                          setDataInput(moment(date).format('YYYY/MM/DD'));
                        }}
                        locale={ja}
                        customInput={<DatepickerInput />}
                      >
                        <div style={{ padding: '10px 9px 2px' }}>
                          <button
                            className={`${style['btn']} ${style['btn-today']}`}
                            onClick={() => {
                              closeCalendar();
                              setStartDate(new Date());
                              setDataInput(moment(new Date()).format('YYYY/MM/DD'))
                            }}
                          >
                            今日
                          </button>
                          <button className={`${style['btn']} ${style['btn-clear']}`} onClick={() => { setDataInput(''); closeCalendar() }}>クリア</button>
                          <button
                            className={`${style['btn']} ${style['btn-close']}`}
                            onClick={() => {
                              closeCalendar();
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
                <p style={{ width: '50px', height: '20px', marginLeft: '10px', fontSize: '12px', color: '#333', fontWeight: '300', textAlign: 'right'}}>19時まで</p>
              </div>
            </div>
          </section>
          {isErrorAnnouncementDate1 == false &&
            <>
              <p style={{ textAlign: 'left', marginLeft: '36px', fontSize: '12px', color: 'red' }}>選考結果発表日は稼働開始日より前の日付を設定してください。</p>
            </>
          }
          {isErrorAnnouncementDate2 == false &&
            <>
              <p style={{ textAlign: 'left', marginLeft: '36px', fontSize: '12px', color: 'red' }}>選考結果発表日は締切日時より後の日時を設定してください。</p>
            </>
          }
          <br />
          <p style={{ textAlign: 'left', margin: '0px 30px 20px 30px', fontSize: '12px', color:'#bf0000', padding: '10px 32px 17px 23px', borderRadius: '6px', fontWeight: 'normal', fontStretch: 'normal', fontStyle: 'normal', lineHeight: '1.42', fontFamily: 'HiraginoSans-W6', backgroundColor: 'rgba(235, 145, 170, 0.19)'        
        }}>
            &lt;注意&gt;<br />
            ■全応募者の選考結果発表日を延長します。<br />
            キャストはスケジュールをキープして選考結果をお待ちです。<br />
            選考結果発表日を延長した場合、 他のお仕事の調整に影響し 「辞退」の可能性が高くなります。<br />
            予めご了承くださいませ。<br /><br />

            ■選考時間は設定した日付の19時までです。<br />
            19時を過ぎると [未判定] のキャストは自動的に [不合格] となります。<br />
            設定した日付の19時までに全応募者の選考をお願いいたします。
          </p>
          <div className={style['modal-footer']}>
            {!checkDateAfter(dataInput) && checkFormatDate(dataInput) && checkAnnounceDateAfterWorkStartDate(dataInput) && checkAnnounceDateBeforeRecruitmentEndDate(dataInput) ? (
              <ButtonModal variant="outlined" startIcon={<CloudUploadIcon />} onClick={handleShowPopUp}>
                登録
              </ButtonModal>
            ) : (
              <ButtonModal disabled variant="outlined" startIcon={<CloudUploadIcon />}>
                登録
              </ButtonModal>
            )}
            <ButtonModal variant="contained" onClick={props.onClose}>
              キャンセル
            </ButtonModal>
          </div>
        </div>
      </Dialog>
      {showConfirm && <ExtensionConfirm date={startDate} open={showConfirm} data={props.data} onClose={() => setShowConfirm(false)} />}
    </>
  );
};

export default ExtensionModal;
