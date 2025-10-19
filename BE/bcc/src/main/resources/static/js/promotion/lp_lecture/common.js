$win = $(window);
$winWidth = $win.width();

$(function () {
  var headerHight = $('.header').outerHeight();
  var $win = $(window);
  $('.js-scroll').click(function() {
    var href = $(this).attr("href");
    var target = $(href == "#" || href == "" ? "body" : href);
    var position = target.offset().top - headerHight;
    $("html, body").animate({
      scrollTop: position
    }, 500, "swing");
    return false;
  });
  $win.on('load scroll', function () {
    var scrollTop = $win.scrollTop();
    var scrollHeight = $(window).scrollTop() + $(window).height();
    var about = $('.about').offset().top;
    var footer = $('.footer').offset().top;
    if (scrollTop >= about) {
      $('.o-scroll').addClass('is-show');
    } else {
      $('.o-scroll').removeClass('is-show');
    }
    if (scrollHeight >= footer) {
      $('.o-scroll').addClass('is-bottom');
    } else {
      $('.o-scroll').removeClass('is-bottom');
    }
    if ($winWidth > 768) {
      var scrollTop = $win.scrollTop();
      var showPos = 50;
      if (scrollTop >= showPos) {
        $('.header').addClass('is-scroll');
        $('.header__body').addClass('is-scroll');
        $('.gnav').addClass('is-scroll');
      } else {
        $('.header').removeClass('is-scroll');
        $('.header__body').removeClass('is-scroll');
        $('.gnav').removeClass('is-scroll');
      }
    }
  });
  if ($winWidth < 768) {
    $('.hamburger').click(function () {
      $('.gnav').toggleClass('is-show');
      $('.header__menu__bar').toggleClass('is-anime');
    });
  }
});