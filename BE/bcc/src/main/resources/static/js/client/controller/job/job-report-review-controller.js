(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobReportReviewController',['$modalInstance', '$modal', '$timeout', 'job', 'report', 'settlementResource', 'evaluationResource', 'reportResource', 'bootstrapModal', 'errorHandler', 'urlSmallService',
        function($modalInstance, $modal, $timeout, job, report, settlementResource, evaluationResource, reportResource, bootstrapModal, errorHandler, urlSmallService) {
            var ctrl = this;

            ctrl.job = job;
            ctrl.report = report;

            //評価コメント用配列
            ctrl.checkBox = ["ポージングが良かった","表情が良かった","姿勢が良かった","遅刻してきた","態度が悪かった","必要な持ち物を用意してこなかった"]

            $timeout(function(){
                ctrl.checkBoxChecked();
            },100);

            ctrl.checkBoxChecked = function() {
              //配列内の文字列をカンマ区切りで分割
              ctrl.sprReview = ctrl.report.review.split(",");
              //分割した配列ごとにチェック
              for(var i=0 ; i < ctrl.sprReview.length; i++){
                // alert(ctrl.sprReview[i]);

                  if (ctrl.checkBox.indexOf(ctrl.sprReview[i]) != -1) {
                    // alert(ctrl.sprReview[i] + "が送信済みです");

                    //チェックボックスの値をtrueに
                    document.getElementById(ctrl.sprReview[i]).checked = true;

                  }else{
                    //ないctrl.sprReview[i]とはテキストボックスなので値を入れる
                    document.plus.othertext.value = ctrl.sprReview[i];
                  }
              };
            }


            ctrl.transportationFeeType = {
                0 : "--",
                1 : "固定",
                2 : "実費支給"
                //3 : "その他"
            }

            //格納用の配列
            ctrl.evaluationCommentList =[];

            //モデルチェックボックスクリック時
                ctrl.clickCheckBox = function(comment){
                    if(ctrl.evaluationCommentList.indexOf(comment) >= 0){
                            ctrl.evaluationCommentList.splice(ctrl.evaluationCommentList.indexOf(comment), 1)
                      }else{
                            ctrl.evaluationCommentList.push(comment);
                      }
                }


            //送信ボタン
            ctrl.sendToButton = function () {

              //評価の値がnullならエラーメッセージを出す
              // if(ctrl.report.clientEvaluation == null){
              //   bootstrapModal.alert("評価を入力してください");
              // }else{

                //配列ctrl.evaluationCommentListとテキストボックスが空なら、エラー画面を出す。
                if(ctrl.evaluationCommentList.length > 0){
                  // bootstrapModal.alert("チェック済みです");

                }else{

                  if(document.plus.othertext.value != ""){
                    // bootstrapModal.alert("テキストボックスに入力済みです");
                    }else{
                      bootstrapModal.alert('チェックかフリーテキストの何れかを入力してください');

                      //両方とも無いので終了
                      return;
                  };

                };//ここまでif

                //テキストボックスに入力があれば、配列に追加
                if(document.plus.othertext.value != ""){

                  //,を含まないよう弾く
                  if (document.plus.othertext.value.match(/,/)) {

                    //strに,を含む場合、全て置換してから送信
                    while (document.plus.othertext.value.indexOf(",",0) != -1 )
                    {
                      document.plus.othertext.value=document.plus.othertext.value.replace(",","、");
                    }
                  };

                  //配列の最後に、テキストボックスの文字列を追加
                  ctrl.evaluationCommentList.push(document.plus.othertext.value);
                };

                //データを送信する
                ctrl.sendThis();

              // };//ここまで評価が入っている場合のif

            };


            //データを送信する  現在、evaluationの値を入れないとjava側が受け取ってくれないので修正待ち。evaluation: ctrl.report.clientEvaluation
            ctrl.sendThis = function(){
              evaluationResource.post({jobId: ctrl.job.id, modelId: ctrl.report.model.userId, comment: ctrl.evaluationCommentList}, function (data) {
                bootstrapModal.alert("送信しました");
                // モーダルを閉じる
                ctrl.close();

              }, function (err) {
                  errorHandler.handle(err);
              });

            };




            // 閉じる
                ctrl.close = function () {
                    $modalInstance.close();
                }


            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            };

            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            }
        }
    ]);
})();
