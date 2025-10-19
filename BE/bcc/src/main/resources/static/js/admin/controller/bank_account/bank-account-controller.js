(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('BankAccountController', ['errorHandler', '$scope', '$modal', '$q', 'bootstrapModal', 'bankAccountResource', '$timeout', 'settlementStatus',
        function(errorHandler, $scope, $modal, $q, bootstrapModal, bankAccountResource, $timeout,settlementStatus) {
            var ctrl = this;
            ctrl.settlementStatus = settlementStatus;

            //helpモーダルを生成
            ctrl.openHelpModal = function(){
                bootstrapModal.help('<div style="text-align: center;padding: 10px">入力例：プロフィールコードをカンマで区切ることで複数の対象者を指定できます。</div>' +
                    '<div style="text-align: center;padding: 10px;color: #CE0000">NjIxMQfdb8,MTE1MzAe0d6,OTQwNQ5e97,XXXXXXXXXX,XXXXX<br/>' +
                'XXXXX,XXXXXXXXXX,XXXXXXXXXX,XXXXXXXXXX,XXXXXXXXXX,XX<br/>' +
                'XXXXXXXX,XXXXXXXXXX,XXXXXXXXXX,XXXXXXXXXX</div>',null,"出力対象",0,0).result.then(function () {
                });
            };

            ctrl.errorFileType = false

            ctrl.validateFile = function  (){
                let csv = ctrl.csv.name.split('.');
                if('csv' !== csv[csv.length -1].toLowerCase()){
                 ctrl.errorFileType = true;
                }else{
                    ctrl.errorFileType = false;
                }

            }

            ctrl.uploadCsv = function () {

                bankAccountResource.uploadCsv(ctrl.csv, function (data) {
                    var a = document.createElement("a");
                    a.href = 'api/bankAccount/csv';
                    a.click();
                }, function (err) {
                    ctrl.csv = null;
                    document.getElementById("uploadCsv").value = "";
                    errorHandler.handle(err);
                });

            };

            ctrl.datePicker = function($event, openFlag){
                // カレンダーUIの設定
                $event.preventDefault();
                $event.stopPropagation();
                $timeout(function () {
                    ctrl[openFlag] = !ctrl[openFlag];
                });
            };
            
            ctrl.dateUpdate = function(date,type){
            	if(type=="start"){
            		ctrl.startLimit = date.getFullYear()+""+("0"+(date.getMonth()+1)).slice(-2)+""+("0"+date.getDate()).slice(-2);
            		console.log(ctrl.startLimit);
            	}else{
            		ctrl.endLimit = date.getFullYear()+""+("0"+(date.getMonth()+1)).slice(-2)+""+("0"+date.getDate()).slice(-2);
            		console.log(ctrl.endLimit);
            	}
            };
        }
    ])
    .config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
        // カレンダーUIの設定
        angular.extend(datepickerConfig, {
          showWeeks: false,
          formatDay: 'd'
        })

        angular.extend(datepickerPopupConfig, {
          currentText: '今日',
          clearText: 'クリア',
          closeText: '閉じる'
        });
      }]);
})();
