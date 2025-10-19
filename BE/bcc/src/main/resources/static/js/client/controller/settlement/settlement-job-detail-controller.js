(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('SettlementJobDetailController',['$modalInstance', 'job', '$modal', 'prefectureValue', 'approvalStatus', 'passLevel', 'settlementResource',
        function($modalInstance, job, $modal, prefectureValue, approvalStatus, passLevel, settlementResource) {
            var ctrl = this;

            //job-list-controllerから受け渡し
            ctrl.job = job;

            // js/client/value/配下のJSから取得
            ctrl.prefecture = prefectureValue;
            ctrl.approvalStatus = approvalStatus;
            ctrl.passLevel = passLevel;

            //都道府県IDを分割
            if(ctrl.job.workPrefectureId){
                var workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                for(var i = 1;i <= 47;i++){
                    ctrl.job["workPrefectureId" + i] = workPrefectureIdArr[i - 1] > 0 ? true : false;
                }
            }

            //各地域ごとの値の有無
            //東北
            if(ctrl.job.workPrefectureId2 || ctrl.job.workPrefectureId3 || ctrl.job.workPrefectureId4 || ctrl.job.workPrefectureId5 || ctrl.job.workPrefectureId6 || ctrl.job.workPrefectureId7){
                ctrl.job.workPrefectureTohoku = true;
            }
            //関東
            if(ctrl.job.workPrefectureId8 || ctrl.job.workPrefectureId9 || ctrl.job.workPrefectureId10 || ctrl.job.workPrefectureId11 || ctrl.job.workPrefectureId12 || ctrl.job.workPrefectureId13 || ctrl.job.workPrefectureId14){
                ctrl.job.workPrefectureKantou = true;
            }
            //中部
            if(ctrl.job.workPrefectureId15 || ctrl.job.workPrefectureId16 || ctrl.job.workPrefectureId17 || ctrl.job.workPrefectureId18 || ctrl.job.workPrefectureId19 || ctrl.job.workPrefectureId20 || ctrl.job.workPrefectureId21 || ctrl.job.workPrefectureId22 || ctrl.job.workPrefectureId23){
                ctrl.job.workPrefectureCyubu = true;
            }
            //関西
            if(ctrl.job.workPrefectureId24 || ctrl.job.workPrefectureId25 || ctrl.job.workPrefectureId26 || ctrl.job.workPrefectureId27 || ctrl.job.workPrefectureId28 || ctrl.job.workPrefectureId29 || ctrl.job.workPrefectureId30){
                ctrl.job.workPrefectureKansai = true;
            }
            //中国
            if(ctrl.job.workPrefectureId31 || ctrl.job.workPrefectureId32 || ctrl.job.workPrefectureId33 || ctrl.job.workPrefectureId34 || ctrl.job.workPrefectureId35){
                ctrl.job.workPrefectureCyugoku = true;
            }
            //四国
            if(ctrl.job.workPrefectureId36 || ctrl.job.workPrefectureId37 || ctrl.job.workPrefectureId38 || ctrl.job.workPrefectureId39){
                ctrl.job.workPrefectureShikoku = true;
            }
            //九州
            if(ctrl.job.workPrefectureId40 || ctrl.job.workPrefectureId41 || ctrl.job.workPrefectureId42 || ctrl.job.workPrefectureId43 || ctrl.job.workPrefectureId44 || ctrl.job.workPrefectureId45 || ctrl.job.workPrefectureId46 || ctrl.job.workPrefectureId47){
                ctrl.job.workPrefectureKyusyu = true;
            }

            ctrl.transportationFeeType = {
                0 : "--",
                1 : "固定",
                2 : "実費支給"
                //3 : "その他"
            }


            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();