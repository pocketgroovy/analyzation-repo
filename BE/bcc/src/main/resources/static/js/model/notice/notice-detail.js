(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('NoticeDetailController',["$scope", "$rootScope", "$filter", "$modal", "$window","noticeGenreValue", "noticeCategoryType", "messageReplaceValue",
        function($scope, $rootScope, $filter, $modal, $window, noticeGenreValue, noticeCategoryType, messageReplaceValue){
            var ctrl = this;

            ctrl.noticeGenre = noticeGenreValue;
            ctrl.noticeCategoryType = noticeCategoryType;
            ctrl.messageReplaceValue = messageReplaceValue;

            // 戻る
            ctrl.return = function(){
                $window.location.pathname = '/cast/notice';
            }
        }]);
})();
