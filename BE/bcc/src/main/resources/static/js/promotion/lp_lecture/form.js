$(document).ready(function() {
  $("#editform").click(function() {
    $("#action").val('edit');
    $('#form').submit();
  });
  $("#submitform").click(function() {
    $("#action").val('submit');
    $('#form').submit();
  });
});
