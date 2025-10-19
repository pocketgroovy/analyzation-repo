import style from './style.module.css'
import React from 'react'
import Image from 'next/image'

const SelectOption = React.memo(({ selectedOption, handleChangeInput, handleSave }: any) => {
  return (
    <>
      <div className={style['magazine-image']}>
        <Image src="/images/FE/cast/magazine_image.png" alt="" width="750" height="320" />
      </div>
      <div className={style['setting-magazine-field']}>
        <div className={style['setting-magazine-title']}>
          <span className={style['setting-magazine-title-text']}>受信設定</span>
        </div>
        <div>
          <div className={style['radio-selection']}>
            <input
              id="option1"
              type="radio"
              value="1"
              checked={selectedOption === 1}
              onChange={() => handleChangeInput(1)}
              className={style['custom-radio-input']}
            />
            <div className={style['selection-label']} onClick={() => handleChangeInput(1)}>
              配信を希望する
            </div>
          </div>
          <div className={style['radio-selection']}>
            <input
              id="option2"
              type="radio"
              value="0"
              checked={selectedOption === 0}
              onChange={() => handleChangeInput(0)}
              className={style['custom-radio-input']}
            />
            <div className={style['selection-label']} onClick={() => handleChangeInput(0)}>
              配信を希望しない
            </div>
          </div>
        </div>
        <div className={style['button-save-box']}>
          <button className={style['button-save']} onClick={() => handleSave(selectedOption)}>
            保存
          </button>
        </div>
      </div>
    </>
  )
})

SelectOption.displayName = 'SelectOption'
export default SelectOption
