(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('subscriberStatus',  
                {
                   0 : "応募中",
                   1 : "辞退",
                   2 : "合格",
                   3 : "検討中",
                   4 : "不合格"
                });
})();