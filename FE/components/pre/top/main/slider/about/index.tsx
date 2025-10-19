import Image from "next/image";
import React, {useState} from "react";
import Slider from "react-slick";
import maincss from '../../main.module.css';


const AboutSlider = () =>  {

  const [slideIndex, setSlideIndex] = useState(0);

  function PrevArrow(props: any) {
    const { onClick } = props;
    return (
      <div
        className={maincss['logouttop-slide-prev']}
        onClick={onClick}
      />
    );
  }

  function NextArrow(props: any) {
    const { onClick } = props;
    return (
      <div
        className={maincss['logouttop-slide-next']}
        onClick={onClick}
      />
    );
  }

  const settings = {
    autoplay: false,
    dots: true,
    variableWidth: true,
    centerMode: true,
    centerPadding: '0px',
    slidesToShow: 3,
    arrows: true,
    appendDots: (dots: any) => (
      <div
        style={{
          bottom: "490px",
        }}
      >
        <ul className={maincss['logouttop-slide-dots']}> {dots} </ul>
      </div>
    ),
    customPaging: (i:any) => (
      <div  className={[maincss['logouttop-slide-dots__btn'], slideIndex == i ? maincss['logouttop-slide-dots__btn--blue'] : maincss['logouttop-slide-dots__btn--white'] ].join(' ')}>
        {'キャスト登録数'}
      </div>
    ),
    prevArrow: <PrevArrow />,
    nextArrow: <NextArrow />,
    speed: 200,
    responsive: [
    {
      breakpoint: 769,
      settings: {
        slidesToShow: 1
      },
    },
    ],
    afterChange: (next: any) => setSlideIndex(next)
};

  const items = [
    {
      id: 0, 
      num: 1,
      title: "圧倒的\nキャスト登録数", 
      text: "さまざまな才能を持つキャストが30,000名以上登録",
      img: '/images/logouttop/about-1.svg'
    },
    {
      id: 1, 
      num: 2,
      title: "業界最高水準の\nコストパフォーマンス", 
      text: "お仕事依頼（オファー登録）は一切無料<br />起用人数に応じたシンプルな料金設定",
      img: '/images/logouttop/about-2.svg'
    },
    {
      id: 2, 
      num: 3,
      title: "サイト上で\n支払・契約を完結", 
      text: "報酬の支払いは弊社が行いますので、源泉徴収などの面倒な事務処理も一切必要ありません。",
      img: '/images/logouttop/about-3.svg'
    },
  ]

    return (
        <Slider {...settings} className={[maincss['logouttop-about__contents'], maincss.sp, maincss['logouttop-slider']].join(' ')}>
            {items && items.map((item: any, index: any) => {
              return (
                <div key={index} className={[maincss['logouttop-about__box'], slideIndex == item.id ? maincss['logouttop-slide-current'] : null ].join(' ')}>
                  <p className={maincss['logouttop-about__num']}>{item.num}</p>
      						<p style={{whiteSpace: 'pre-line'}} className={maincss['logouttop-about__about']} dangerouslySetInnerHTML={{ __html: item.title }}></p>
			      			<p className={maincss['logouttop-about__img']}><Image src={item.img} alt="" width="147" height="140" /></p>
						      <p className={maincss['logouttop-case__contents__text']} dangerouslySetInnerHTML={{ __html: item.text }}></p>
                </div>
              )
            })}
        </Slider>
    );
  }

  export default AboutSlider;