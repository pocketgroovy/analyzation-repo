(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('SettlementSubscriberController',
    ['$scope', '$modalInstance', 'errorHandler', '$timeout', 'bootstrapModal', '$window', 'prefectureValue', 'settlement', 'settlementSubscriberResource', 'jobSubscriberBulkStatusResource', 'jobSubscriberSendAllMessage', 'jobSubscriberCheckAllStatusResource', '$modal', 'subscriberStatus', 'settlementOrderResource', 'modelLikeResource','modalResolver', '_',
    function ($scope, $modalInstance, errorHandler, $timeout, bootstrapModal, $window, prefectureValue, settlement, settlementSubscriberResource, jobSubscriberBulkStatusResource, jobSubscriberSendAllMessage, jobSubscriberCheckAllStatusResource, $modal, subscriberStatus, settlementOrderResource, modelLikeResource, modalResolver, _) {
      var ctrl = this;


      //ドメイン名を取得
      ctrl.domainNameGet = document.domain;

      ctrl.prefectureValue = prefectureValue;

//      ctrl.subscriberNumber = job.subscriberNumber;
      // js/client/value/配下のJSから取得
      ctrl.subscriberStatus = subscriberStatus;
      ctrl.settlementPageFlag = true;
      ctrl.subscriberStatusSelect = {
        2 : "合格",
        3 : "検討中",
        4 : "不合格"
      }
    ctrl.targetsubscribersStatusSelect = {
        0 : "合格&検討中",
        2 : "合格",
        3 : "検討中"
    }

      ctrl.job = settlement.job;

      // 応募者一覧を取得する
      settlementSubscriberResource.getPage({id: settlement.id,jobid: ctrl.job.id, number: 0, size: 20}, function (data) {
        ctrl.page = data;
        ctrl.page.number++;
        ctrl.setStatusCheck();
      }, function (err) {
          errorHandler.handle(err);
      });

      ctrl.setStatusCheck = function(){
        // 一括処理用
        ctrl.statusCheckLength = 0;
        ctrl.statusCheckArr = [];
        ctrl.statusCheckedValue = null;
        if(ctrl.subscriberNumber != 0) {
          for (var i = 0; i < ctrl.page.numberOfElements; i++){
            ctrl.subscriberCheckStatusApp = ctrl.page.content[i].job.subscriberCheckStatusApp;
            ctrl.subscriberCheckStatusPass = ctrl.page.content[i].job.subscriberCheckStatusPass;
            ctrl.subscriberCheckStatusSub = ctrl.page.content[i].job.subscriberCheckStatusSub;
          }

        }

        var statusParam = [2];
        if(ctrl.job.jobType == 1){
            statusParam = [8,9];
        }
        // 応募者合格者総数を取得する
        settlementSubscriberResource.getSubscriberStatusCount({id: ctrl.job.id, statuses: statusParam, settlementStatuses: [0], jobType: ctrl.job.jobType}, function (data) {
          ctrl.settlementEnableCount = data.result;
        }, function (err) {
            errorHandler.handle(err);
        });
        // END 一括処理用

      }


      // 応募者一覧を取得する（「合否ステータスでソート」ボタン押下時）
      ctrl.subscriberSortBtn = function() {
        ctrl.sortColumnValue = 'subscriberStatus';
        ctrl.orderValue = 'asc';

        settlementSubscriberResource.getPage({
          id: ctrl.job.id,
          number: 0,
          size: 20,
          sortColumn: ctrl.sortColumnValue,
          order: ctrl.orderValue
        },function (data) {
          ctrl.page = data;
          ctrl.page.number++;
          ctrl.subscriberSortFlag = 1;
        }, function (err) {
          errorHandler.handle(err);
        });
      }

      ctrl.subscriberSort = function(sutatus,order) {
          ctrl.sortColumnValue = sutatus;
          ctrl.orderValue = order;

          settlementSubscriberResource.getPage({
            id: ctrl.job.id,
            number: 0,
            size: 20,
            sortColumn: ctrl.sortColumnValue,
            order: ctrl.orderValue
          },function (data) {
            ctrl.page = data;
            ctrl.page.number++;
            ctrl.subscriberSortFlag = 1;
          }, function (err) {
            errorHandler.handle(err);
          });
        }

      // ページ変換
      // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
      ctrl.load = function () {
        if(ctrl.subscriberSortFlag == null || ctrl.subscriberSortFlag == undefined || ctrl.subscriberSortFlag == 0) {
          ctrl.sortColumnValue = null;
          ctrl.orderValue = null;
        }
      }

      ctrl.subscriberSortClear = function() {
        ctrl.subscriberSortFlag = 0;
        ctrl.load();
      }

      // 判定画面
      ctrl.openDecisionModal = function (subscriber) {
        var instance = $modal.open({
          templateUrl: 'subscriber_decision_modal',
          controller: 'SubscriberDecisionController as ctrl',
          size: 'lg',
          resolve: {
            subscriber : function () {
              return {
                subscriber : angular.copy(subscriber),
                noReload : true
              }
            }
          }
        });
        instance.result.then(function(){
          ctrl.load();
        });
      }

      // 応募者詳細
      ctrl.openStatusCommentModal = function (subscriber) {
        var instance = $modal.open({
          templateUrl: 'subscriber_detail_modal',
          controller: 'SubscriberDetailController as ctrl',
          size: 'lg',
          resolve: {
            subscriber : function () {
              return {
                subscriber : angular.copy(subscriber),
                noReload : true
              }
            }
          }
        });
        instance.result.then(function(){
          ctrl.load();
        });
      }

      // メッセージ詳細画面
      ctrl.openMessageDetailModal = function (subscriber) {
        subscriber.subscriberId = subscriber.id;
        $modal.open({
          templateUrl: 'message_details_modal',
          controller: 'MessageDetailsController as ctrl',
          size: 'lg',
          resolve: {
            message : function () {
              return angular.copy(subscriber);
            }
          }
        });
      }

      // 合格者数確認
      ctrl.subscriberSettlementEnable = function(){
        return ctrl.settlementEnableCount > 0;
      }

      // 決済詳細画面
      ctrl.openJobSettlementDetailModal = function () {
        $modal.open({
          templateUrl: 'settlement_detail_modal',
          controller: 'JobSettlementDetailsController as ctrl',
          size: 'lg',
          resolve: {
            job : function () {
              return angular.copy(ctrl.job);
            },
            settlement : modalResolver.resolve(function(){
                if(ctrl.job.jobType == 0){
                    return settlementOrderResource.getCaluculateJob({id : job.id});
                }else{
                    return settlementOrderResource.getCaluculateOffer({id : job.id});
                }
            })
          }
        });
      }

        // 決済内容詳細画面(カード決済しないアカウント用)
        ctrl.openInvoiceDetailModal = function () {
            $modal.open({
                templateUrl: 'invoice_detail_modal',
                controller: 'JobInvoiceDetailsController as ctrl',
                size: 'lg',
                resolve: {
                    job : function () {
                        return angular.copy(ctrl.job);
                    },
                    settlement : modalResolver.resolve(function(){
                        if(ctrl.job.jobType == 0){
                            return settlementOrderResource.getCaluculateJob({id : job.id});
                        }else{
                            return settlementOrderResource.getCaluculateOffer({id : job.id});
                        }
                    })
                }
            });
        }

      ctrl.confirmCheckMessage = "合格に設定します。合格に設定すると課金対象となります。本当によろしいですか"; //初期設定（changeしなかった場合）
      ctrl.confirmBulkMessage = "合格に設定します。合格に設定すると課金対象となります。本当によろしいですか"; //初期設定（changeしなかった場合）
      ctrl.change = function(){
        if(ctrl.subscriberForm.subscriberCheckStatus == 2){
          ctrl.confirmCheckMessage = "合格に設定します。合格に設定すると課金対象となります。本当によろしいですか";
        }else{
          ctrl.confirmCheckMessage = ctrl.subscriberStatusSelect[ctrl.subscriberForm.subscriberCheckStatus] + "に設定します。よろしいですか？";
        }
        if(ctrl.subscriberForm.subscriberBulkStatus == 2){
          ctrl.confirmBulkMessage = "合格に設定します。合格に設定すると課金対象となります。本当によろしいですか";
        }else{
          ctrl.confirmBulkMessage = ctrl.subscriberStatusSelect[ctrl.subscriberForm.subscriberBulkStatus] + "に設定します。よろしいですか？";
        }
      }

      // チェック一括応募者判定
      ctrl.checkSubscriberSave = function() {
        ctrl.subscriberForm.id = ctrl.job.id;
        ctrl.subscriberForm.subscriberStatus = parseInt(ctrl.subscriberForm.subscriberCheckStatus, 10);
        // チェックボックスがtrueのidを格納する
        ctrl.subscriberForm.subscriberList = "";
        for(var checkId in ctrl.subscriberForm.checkSubscriber){
          if(ctrl.subscriberForm.subscriberList != ""){
            ctrl.subscriberForm.subscriberList += ","
          }
          if(ctrl.subscriberForm.checkSubscriber[checkId] == true){
            ctrl.subscriberForm.subscriberList += checkId;
          }
        }
        delete ctrl.subscriberForm.checkSubscriber;
        delete ctrl.checkAll;
        jobSubscriberCheckAllStatusResource.save(ctrl.subscriberForm, function (data) {
            bootstrapModal.alert('ステータスを登録しました').result.then(function () {
                ctrl.load();
            });
          }, function (err) {
            errorHandler.handle(err);
            console.log(err);
        });
      }

      // 一括応募者判定
      ctrl.bulkSubscriberSave = function() {
        ctrl.subscriberForm.id = ctrl.job.id;
        ctrl.subscriberForm.subscriberStatus = parseInt(ctrl.subscriberForm.subscriberBulkStatus, 10);
        jobSubscriberBulkStatusResource.save(ctrl.subscriberForm, function (data) {
            bootstrapModal.alert('ステータスを登録しました').result.then(function () {
              $window.location.reload();
            });
          }, function (err) {
            errorHandler.handle(err);
            console.log(err);
        });
      }

      // 一括メッセージ送信
    ctrl.sendMessage = function(jobType) {
        if(ctrl.allSendMessage != null && (ctrl.targetStatus == 0 || ctrl.targetStatus == 2 || ctrl.targetStatus == 3)){
            jobSubscriberSendAllMessage.save({
                id: ctrl.job.id,
                jobType: ctrl.job.jobType,
                targetStatus: ctrl.targetStatus,
                message: ctrl.allSendMessage
            },
            function(data) {
                bootstrapModal.alert('メッセージを送信しました').result.then(function () {
//              $window.location.reload();
                    ctrl.allSendMessage = null;
                    ctrl.targetStatus = "-1";
                });
            },
            function (err) {
                errorHandler.handle(err);
                console.log(err);
            });
        }
    }

      // キャンセル
      ctrl.dismiss = function() {
          $modalInstance.dismiss();
      }

    //お気に入り更新
        ctrl.addModelLike = function (modelId,statusValue) {
            var modelIds = [];
            modelIds.push(modelId);

            modelLikeResource.update({
                modelIds: modelIds,
                status: statusValue
            }, function (data) {
                bootstrapModal.alert('ステータスを登録しました').result.then(function () {});
            }, function (err) {
                errorHandler.handle(err);
            });
        }

        ctrl.pageChange = function(path,profileCode){
            $window.open(path + profileCode,"_blank");
        };

        // メッセージ詳細画面
        ctrl.openDetailModal = function (message) {
            // 現在のページ番号を取得
            if(ctrl.page.number == 0) {
                ctrl.pageNumber = 1;
            } else if(ctrl.page.number >= 1) {
                ctrl.pageNumber = ctrl.page.number;
            }

            var instance = $modal.open({
                templateUrl: 'message_details_modal',
                controller: 'MessageDetailsController as ctrl',
                size: 'lg',
                resolve: {
                    message : function () {
                        return angular.copy(message);
                    }
                }
            });
            instance.result.then(function(){
                ctrl.page.number = ctrl.pageNumber;
                ctrl.load();
            }, function(){
                ctrl.page.number = ctrl.pageNumber;
                ctrl.load();
            });
        };

        ctrl.setCheckBox = function(content){
            content.forEach(function(val,index,array){
                if(val.subscriberStatus == 0 || val.subscriberStatus == 3){
                    ctrl.subscriberForm.checkSubscriber[val.id] = !ctrl.subscriberForm.checkSubscriber[val.id];
                }
            });
        }

        //helpモーダルを生成
        ctrl.openHelpModal = function(){
            bootstrapModal.help('<img src="/images/model/client-icon.png" style="width:100%" alt=""/>',null,"アイコンの説明",0,0).result.then(function () {
            });
        }

    }
  ]);
})();