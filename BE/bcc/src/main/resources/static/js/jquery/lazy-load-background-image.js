
$(function() {
    $('[style*="background-image"]').each(function(){
        $(this).attr("data-src",$(this).attr("style"));
        $(this).removeAttr("style");
        $(this).attr("data-src",$(this)[0].dataset.src.split("'")[1]);
        $(this).addClass("lazy");
    })
    $('.lazy').lazy({
        threshold:500
    });
});