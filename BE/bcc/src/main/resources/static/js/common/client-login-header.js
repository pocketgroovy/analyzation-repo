$(function(){

    /*
    // スライダー
    $('.top-slider').slick({
        slidesToShow: 3,
        arrow: true,
        autoplay: true,
        autoplaySpeed: 3500,
        dots: true,
        prevArrow: '<a class="slick-prev" href="#"></a>',
        nextArrow: '<a class="slick-next" href="#"></a>',
        responsive: [
            {
                breakpoint: 769,
                settings: {
                    slidesToShow: 1
                }
            }
        ]
    });
     */

    // ハンバーガーメニュー
    var hbgbtn = $('.header-hbgbtn');
    var hbgpanel = $('.menupanel');
    var cover = $('.menucover');
    hbgbtn.on('click', function(){
        hbgbtn.toggleClass('pushed');
        hbgpanel.toggleClass('open');
        cover.toggleClass('on');
    });

});