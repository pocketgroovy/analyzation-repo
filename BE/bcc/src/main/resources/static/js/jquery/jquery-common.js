jQuery(function() {

  //サイドナビ
  $(".list-accordion .list-accordion-head").click(function(){
      $(this).toggleClass('visible');
      $(this).children('.child').toggleClass('visible');
  });

  //imgLiquid
  $('.img-liquid').imgLiquid({
    fill: false
  });

  //select2.js
  $('.select-common').select2();
  $('.select-common-nosearch').select2({
    minimumResultsForSearch: Infinity
  });

  // leftNavScroller();

});

jQuery(window).resize(function() {
  // leftNavScroller();
});



