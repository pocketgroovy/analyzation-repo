(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('SettingSnsController',["$scope", "$http", "$window", "bootstrapModal", "errorHandler", "blogResource",
        function($scope, $http, $window, bootstrapModal, errorHandler, blogResource){
            var ctrl = this;

            ctrl.init = function(sns){
                ctrl.sns = sns;
                if(ctrl.sns.twitterAccessToken)ctrl.clickBtnTw = true;
                if(ctrl.sns.facebookAccessToken)ctrl.clickBtnFb = true;
                if(ctrl.sns.instagramAccessToken)ctrl.clickBtnIg = true;
            }

            ctrl.facebookClick = function () {
                $window.location.pathname = "/cast/api/facebook/signin";
            }

            ctrl.twitterClick = function () {
                $window.location.pathname = "/cast/api/twitter/signin";
            }

            ctrl.instagramClick = function () {
                $window.location.pathname = "/cast/setting/sns/instagram";
            }
            
            ctrl.saveBlogUrl = function (blogUrl) {
                blogResource.save({blogUrl: blogUrl}, function (data) {
                    bootstrapModal.alert('SNS情報が更新されました。').result.then(function () {
                        $window.location.pathname = '/cast/setting';
                    });
                }, function (err) {
                    errorHandler.castUiHandle(err);
                    console.log(err);
                });
            }

            ctrl.changePage = function (path) {
                $window.location.pathname = path;
            }
        }]);
})();
