(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('IncreaseRemunerationController',
    ['errorHandler', '$scope', '$modal', '$q', 'subscriberResource', '$window', 'increaseRemunerationResource', 'settlementOrderCalcResource', 'modalResolver', 'bootstrapModal', 'userMemoResource',
    function(errorHandler, $scope, $modal, $q, subscriberResource, $window, increaseRemunerationResource, settlementOrderCalcResource, modalResolver, bootstrapModal, userMemoResource) {
      var ctrl = this;

      ctrl.sort = {
        column : null,
        value : null
      }
      
      ctrl.sortJobIdCaretReverse = false;
      ctrl.sortJobNameCaretReverse = false;
      ctrl.sortCastNameCaretReverse = false;
      

      ctrl.paymentTiming = null;
      ctrl.paymentType = {
        2: "全て",
        0: "決済前",
        1: "決済後"
      }
      
      ctrl.searchType = function(){
          ctrl.page.number = 1;
          ctrl.load();
      }

      ctrl.approvalStatus = null;

      ctrl.approvalStatusText = {
        0: "ステータス変更前",
        1: "承認済み",
        2: "否認 ",
        3: "決済済み",
        4: "キャスト了承済み",
        5: "キャスト拒否済み",
        6: "取下げ済",
        7: "全て",
      };
      
      ctrl.sort = function(column,value) {
          if(column == 'job'){
              ctrl.sortJobNameCaretReverse = !ctrl.sortJobNameCaretReverse;
          }else if(column == 'jobId'){
              ctrl.sortJobIdCaretReverse = !ctrl.sortJobIdCaretReverse;
          }else{
              ctrl.sortCastNameCaretReverse = !ctrl.sortCastNameCaretReverse;
          }
          ctrl.sort.column = column;
          ctrl.sort.value = value;
          ctrl.page.number = 1;
          ctrl.load();
        }

      // ページ変換
      // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
      ctrl.load = function () {
        if(ctrl.page.number == 0) ctrl.page.number = 1;
        increaseRemunerationResource.getPage({
          number: ctrl.page.number - 1,
          size: ctrl.page.size,
          paymentTiming: ctrl.paymentTiming,
          sortColumn: ctrl.sort.column,
          sortOrder: ctrl.sort.value,
          approvalStatus: ctrl.approvalStatus
        }, function (data) {
          ctrl.page = data;
          ctrl.page.number++;
        }, function (err) {
          errorHandler.handle(err);
        });
      }
      
      ctrl.clear = function(){
          ctrl.sort.column = null;
          ctrl.sort.value = null;
          ctrl.sortJobIdCaretReverse = false;
          ctrl.sortJobNameCaretReverse = false;
          ctrl.sortCastNameCaretReverse = false;
          ctrl.paymentTiming = 2;
          ctrl.page.number = 1;
          ctrl.load();
      }

      //案件詳細モーダル
      ctrl.openJobDetailModal = function (job) {
          $modal.open({
            templateUrl: 'job_detail_modal',
            controller: 'JobDetailController as ctrl',
            size: 'lg',
            resolve: {
              job : function () {
                return angular.copy(job);
              }
            }
          });
      };
      
      //応募者一覧
      ctrl.openSubscriberModal = function(settlement) {
          $modal.open({
              templateUrl: 'settlement_subscriber_modal',
              controller: 'SettlementSubscriberController as ctrl',
              size: 'lg',
              resolve: {
                  settlement : function () {
                      return angular.copy(settlement);
                  }
              }
          });
      }

      ctrl.updateRemuneration = function(status,subscriber,remunerationId){
          if(subscriber.subscriberId != null){
              subscriberResource.updateRemuneration({
                  id: subscriber.subscriberId,
                  status: status,
                  remunerationid : remunerationId
                }, function (data) {
                    console.log(data);
                    bootstrapModal.alert('ステータスが更新されました').result.then(function () {
                        ctrl.load();
                    });
                }, function (err) {
                  errorHandler.handle(err);
              });
          }else{
              subscriberResource.updateRemuneration({
                  id: subscriber.offerId,
                  status: status,
                  remunerationid : remunerationId
                }, function (data) {
                    console.log(data);
                    bootstrapModal.alert('ステータスが更新されました').result.then(function () {
                        ctrl.load();
                    });
                }, function (err) {
                  errorHandler.handle(err);
              });
          }
      };
      

      ctrl.pageChange = function(path,profileCode){
          var domain = window.location.hostname;
          if(domain == "localhost")domain += ":8080";
          var castBijinProfile = window.location.protocol + "//" + domain + path + profileCode;
          $window.open(castBijinProfile,"_blank");
      };

      // 詳細画面
      ctrl.openIncreaseDetailModal = function (increaseRemuneration) {
          $modal.open({
              templateUrl: 'increase_remuneration_detail_modal',
              controller: 'IncreaseRemunerationDetailController as ctrl',
              size: 'lg',
              resolve: {
                  increaseRemuneration : function () {
                      return angular.copy(increaseRemuneration)
                  },
                  settlement : modalResolver.resolve(function(){
                      if(increaseRemuneration.subscriber.subscriberId != null){
                          return settlementOrderCalcResource.getUpdateCaluculateJob({id : increaseRemuneration.subscriber.subscriberId,remunerationId: increaseRemuneration.id});
                      }else{
                          return settlementOrderCalcResource.getUpdateCaluculateOffer({id : increaseRemuneration.subscriber.offerId,remunerationId: increaseRemuneration.id});
                      }
                  })
              }
          });
      }
      
      // 詳細画面
      ctrl.openDetailModal = function (client, adminRole) {
        userMemoResource.get({userId: client.id},
            function (data) {
                $modal.open({
                    templateUrl: 'client_detail_modal',
                    controller: 'ClientDetailController as ctrl',
                    size: 'lg',
                    resolve: {
                        client: function () {
                            return {
                                client: angular.copy(client),
                                agency: ctrl.agency,
                                adminRole: adminRole
                            }
                        },
                        userMemo: function () {
                            return {
                                info: angular.copy(data.userMemo)
                            }
                        }
                    }
                });
            })
      }

      ctrl.checkClientName = function (client) {
          if (client.typeId === 1) {
              if (client.usageCorporateAbbreviation === 0) {
                  return client.name;
              }
              if (client.usageCorporateAbbreviation === 1) {
                  return client.corporateAbbreviation + client.name;
              }
              if (client.usageCorporateAbbreviation === 2) {
                  return client.name + client.corporateAbbreviation;
              }
          }
          return client.name;
      }
    }
  ]);
})();
