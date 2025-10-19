(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('noticeEditController', ['errorHandler','$scope', '$modal', '$modalInstance', 'prefectureValue', 'noticeResource', '$window', 'bootstrapModal', 'noticeGenreValue', 'userTypeValue', 'notice',
        function(errorHandler, $scope, $modal, $modalInstance, prefectureValue, noticeResource, $window, bootstrapModal, noticeGenreValue, userTypeValue, notice) {
            var ctrl = this;

            ctrl.notice = notice;

            ctrl.genre = ctrl.notice.genre;

            ctrl.notice.relatedLinkUrl = ctrl.notice.url;

            ctrl.targetUserType = ctrl.notice.targetUserType;

            ctrl.PrefectureLength = 47;

            // 都道府県の一覧データを取得
            ctrl.prefectureValue = prefectureValue;
            // お知らせの分類データを取得
            ctrl.noticeGenreValue = noticeGenreValue;
            // お知らせの配信対象ユーザーデータを取得
            ctrl.userTypeValue = userTypeValue;

            ctrl.checkAll = function (){
                ctrl["workPrefectureId0"] = true;
                for(var i = 1;i <= ctrl.PrefectureLength;i++){
                    ctrl["workPrefectureId" + i] = true;
                }
            }

            if (ctrl.notice.targetPrefecturesBinarySwitchCsv) {
                var sumCheck = 0;
                ctrl.targetPrefecturesBinarySwitchCsv = ctrl.notice.targetPrefecturesBinarySwitchCsv.split(",");
                for (var i = 1; i <= ctrl.targetPrefecturesBinarySwitchCsv.length; i++) {
                    if(ctrl.targetPrefecturesBinarySwitchCsv[i - 1] == "1"){
                        ctrl["workPrefectureId" + i] =  true;
                        sumCheck ++;
                    }
                }
                if(sumCheck == 0 || sumCheck == ctrl.PrefectureLength){
                    ctrl.checkAll();
                }
            }else {
                ctrl.checkAll();
            }

            // キャンセル
            ctrl.dismiss = function () {
              $modalInstance.dismiss();
            }

            ctrl.getHeader = function () {
                if( ctrl.notice){
                    return "通知詳細";
                }
                return ""
            }



            // 配信対象設定　全国を選択した場合
            ctrl.prefectureSelectAll = function(checked){
                if(checked){
                    ctrl.checkAll();
                }else{
                    for(var i = 1;i <= 47;i++){
                        ctrl["workPrefectureId" + i] = false;
                    }
                }
            }
            // 配信対象設定　全国以外を選択した場合
            ctrl.prefectureSelect = function(){
                var prefTemp = ctrl["workPrefectureId1"];
                for(var i = 2;i <= ctrl.PrefectureLength;i++){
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

                noticeResource.editData({id:notice.id ,notice:notice}, function (data) {
                    bootstrapModal.alert('お知らせが保存されてました。').result.then(function () {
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
