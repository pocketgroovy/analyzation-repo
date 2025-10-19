$(function() {

    $("img").each(function (){
        $(this).addClass("lazy");
    });

    $("img.lazy").each(function(){
        $(this).attr("data-src",$(this).attr("src"));
        $(this).removeAttr("src");
    });

    $('[style*="background-image"]').each(function(){
      $(this).attr("data-src",$(this).attr("style"));
      $(this).removeAttr("style");
      $(this).attr("data-src",$(this)[0].dataset.src.split("'")[1]);
      $(this).addClass("lazy");
    })
    $('.lazy').lazy({
        threshold:500
    });
    $("img.lazy").Lazy({
        threshold:500
    });
});