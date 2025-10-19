(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('castStatus',  
                [{
                   "applicants" : "応募中",
                   "passing" : "合格",
                   "underReview" : "検討中",
                   "failure" : "不合格"
                },
                {
                    "failure" : "不成立",
                    "applicants" : "オファー中",
                    "underReview" : "検討中",
                    "passing" : "成立"
                 }]);
})();