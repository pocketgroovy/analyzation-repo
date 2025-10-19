(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('SnsInstagramController',["$scope", "$http", "$window", "$modal", "bootstrapModal", "errorHandler", "instagramResource",
        function($scope, $http, $window, $modal, bootstrapModal, errorHandler, instagramResource){
            var ctrl = this;

            ctrl.init = function(instagram){
                ctrl.instagram = instagram;
                if(!ctrl.instagram.instagramName)ctrl.instagram.instagramName = "";
                    ctrl.instagramUrl = "https://www.instagram.com/" + ctrl.instagram.instagramName;
            }

            ctrl.instagramDescription = function() {
                var modalHtml = '<div class="modal-header" style="font-size: 14px;font-weight: bold;padding: 15px 30px;text-align: center;"></a>' + "Instagramの設定方法" + '<img src="/images/client/btn_close.png" alt="" ng-click="cancel()" style="cursor:pointer;margin: 0 5px 3px 0;position:absolute;right:20px;width:auto;vertical-align: middle;top:17px;" /></div>';
                modalHtml += '<div class="modal-body" style="white-space: pre-wrap;font-size:12px;">' + '<img src="/images/model/hint_ig.png" style="width:100%" alt=""/>' + '</div>';
                modalHtml += '<div class="modal-footer"><button class="btn btn-warning" style="border-radius: 3px;box-shadow: inset 0 -1px 2px -1px rgba(0,0,0,0.2);padding: 10px 20px;color:white;border: solid 1px #999;color: white;background: #FC9537;" ng-click="cancel()">はい</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            }

            ctrl.updateInstagramUrl = function (accountName) {
                ctrl.instagramUrl = "https://www.instagram.com/" + accountName;
            }
            
            ctrl.save = function (instagram) {
                instagramResource.save(instagram,function(data){
                    bootstrapModal.alert('Instagram設定が更新されました。').result.then(function () {
                        $window.location.pathname = '/cast/setting';
                    });
                },function (err) {
                    errorHandler.castUiHandle(err);
                    console.log(err);
                })
            }

            //各画面への遷移
            ctrl.openPage = function (path) {
                window.open(path,'_blank');
            };

            ctrl.changePage = function (path) {
                $window.location.pathname = path;
            }
        }]);
})();
