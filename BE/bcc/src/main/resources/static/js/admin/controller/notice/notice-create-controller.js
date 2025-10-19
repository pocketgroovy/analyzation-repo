(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('noticeCreateController', ['errorHandler','$scope', '$modal', '$modalInstance', 'prefectureValue', 'noticeResource', '$window', 'bootstrapModal', 'noticeGenreValue', 'userTypeValue',
        function(errorHandler, $scope, $modal, $modalInstance, prefectureValue, noticeResource, $window, bootstrapModal, noticeGenreValue, userTypeValue) {
            var ctrl = this;



            // 都道府県の一覧データを取得
            ctrl.prefectureValue = prefectureValue;
            // お知らせの分類データを取得
            ctrl.noticeGenreValue = noticeGenreValue;
            // お知らせの配信対象ユーザーデータを取得
            ctrl.userTypeValue = userTypeValue;

            // キャンセル
            ctrl.dismiss = function () {
              $modalInstance.dismiss();
            }



            // 配信対象設定　全国を選択した場合
            ctrl.prefectureSelectAll = function(checked){
                if(checked){
                    for(var i = 1;i <= 47;i++){
                        ctrl["workPrefectureId" + i] = true;
                    }
                }else{
                    for(var i = 1;i <= 47;i++){
                        ctrl["workPrefectureId" + i] = false;
                    }
                }
            }
            // 配信対象設定　全国以外を選択した場合
            ctrl.prefectureSelect = function(){
                var prefTemp = ctrl["workPrefectureId1"];
                for(var i = 2;i <= 47;i++){
                    if(ctrl["workPrefectureId" + i] != prefTemp){
                        ctrl["workPrefectureId0"] = false;
                        return false;
                    }
                }
                if(prefTemp){
                    ctrl["workPrefectureId0"] = true;
                }else{
                    ctrl["workPrefectureId0"] = false;
                }
            }

            ctrl.save = function (notice) {
            	notice.genre = parseInt(ctrl.genre);
            	notice.targetUserType = parseInt(ctrl.targetUserType);

                // 都道府県を文字列に変換
                notice.targetPrefecturesBinarySwitchCsv = "";
                for(var i = 1;i <= 47;i++){
                    if(i != 1){
                        notice.targetPrefecturesBinarySwitchCsv += ",";
                    }
                    notice.targetPrefecturesBinarySwitchCsv += ctrl["workPrefectureId" + i] ? 1 : 0;
                    delete ctrl["workPrefectureId" + i];
                }

                noticeResource.create(notice, function (data) {
                    bootstrapModal.alert('お知らせが登録されました').result.then(function () {
                        $window.location.reload();
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });

            }




        }
    ]);
})();
