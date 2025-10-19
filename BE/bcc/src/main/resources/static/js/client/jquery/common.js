$(window).scroll(function () {
  var scrollTop = $(window).scrollTop();
  var spscrollhead = $('.logouttop-spscrollheader');

  if (60 <= scrollTop) {
    spscrollhead.removeClass('logouttop-spscrollheader--hidden');
  } else {
    spscrollhead.addClass('logouttop-spscrollheader--hidden');
  }
});

$(window).scroll(function () {
  var scrollTop = $(window).scrollTop();
  var spscrollhead = $('.logouttop-whitebarscroll');

  if (60 <= scrollTop) {
    spscrollhead.removeClass('logouttop-whitebarscroll--hidden');
  } else {
    spscrollhead.addClass('logouttop-whitebarscroll--hidden');
  }
});

$(window).scroll(function () {
  var scrollTop = $(window).scrollTop();
  var spscrollhead = $('.logouttop-whitebar--hidden');

  if (60 <= scrollTop) {
    spscrollhead.removeClass('logouttop-whitebar');
  } else {
    spscrollhead.addClass('logouttop-whitebar');
  }
});

$(function(){
  var s = $('.logouttop-hbgmenu--60');
  $(window).scroll(function () {
    if ( $(this).scrollTop() > 1 ) {
      s.addClass('logouttop-hbgmenu--60--hidden');
    } else {
      s.removeClass('logouttop-hbgmenu--60--hidden');
    }
  });
});

// スマホハンバーガーメニューボタン周り
$(function () {
  var hbgbtn = $('.logouttop-hbgmenu__btn');
  var hbgbg = $('.logouttop-hbgmenu__bg');
  var hbgmenu = $('.logouttop-hbgmenulist');

  hbgbtn.on('click', function () {
    hbgbtn.toggleClass('logouttop-hbgmenu__btn--pushed');
    hbgbg.toggleClass('logouttop-hbgmenu__bg--on');
    hbgmenu.toggleClass('logouttop-hbgmenulist--open');
  });
});
