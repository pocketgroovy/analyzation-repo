(function(){
    'use strict';

  var app = angular.module('BijinApp');
    app.value('subscriberStatusForCast',  
                {
                   0 : "応募中",
                   //1 : "辞退", //現時点では不要
                   2 : "起用確定",
                   3 : "検討中",
                   4 : "不採用",
                   5 : "",
                   6 : "決済待ち",
                });
})();