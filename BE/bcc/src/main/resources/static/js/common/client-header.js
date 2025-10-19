$(function(){

    //headerスクロールで変化
    $(window).on('load scroll', function(){
        if ($(window).scrollTop() > 100 ) {
            //$('.header-bl').removeClass('green', 1000, "easeOutBounce");
            $('.area-footer-publish__gototop').removeClass("hidden2");
        } else {
            //$('.header-bl').addClass('green', 1000, "easeOutBounce");
            $('.area-footer-publish__gototop').addClass("hidden2");
        }
    });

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